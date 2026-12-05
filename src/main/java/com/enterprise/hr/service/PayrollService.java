package com.enterprise.hr.service;

import com.enterprise.hr.entity.Employee;
import com.enterprise.hr.entity.PayrollRun;
import com.enterprise.hr.entity.Payslip;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Stateless
public class PayrollService {

    @PersistenceContext(unitName = "HrPU")
    private EntityManager em;

    @Inject
    private AuditService auditService;

    public PayrollRun generatePayrollRun(String payPeriod, String username) {
        Long existingCount = em.createQuery("SELECT COUNT(r) FROM PayrollRun r WHERE r.payPeriod = :p", Long.class)
                .setParameter("p", payPeriod)
                .getSingleResult();
        if (existingCount > 0) {
            throw new IllegalStateException("Payroll run already exists for period: " + payPeriod);
        }

        YearMonth ym = YearMonth.parse(payPeriod); // Format: YYYY-MM
        LocalDate periodStart = ym.atDay(1);
        LocalDate periodEnd = ym.atEndOfMonth();

        PayrollRun run = new PayrollRun();
        run.setPayPeriod(payPeriod);
        run.setStatus("DRAFT");
        run.setCreatedBy(username);
        em.persist(run);
        em.flush();

        List<Employee> activeEmployees = em.createQuery(
                "SELECT e FROM Employee e WHERE e.status = 'ACTIVE'", Employee.class).getResultList();

        BigDecimal sumGross = BigDecimal.ZERO;
        BigDecimal sumNet = BigDecimal.ZERO;

        for (Employee emp : activeEmployees) {
            BigDecimal basic = emp.getSalary();
            BigDecimal dailyRate = basic.divide(BigDecimal.valueOf(30), 2, RoundingMode.HALF_UP);

            // 1. البدلات (15% بدل انتقال وسكن)
            BigDecimal allowances = basic.multiply(new BigDecimal("0.15")).setScale(2, RoundingMode.HALF_UP);

            // 2. خصم الإجازات غير مدفوعة الأجر المعتمدة خلال الشهر
            BigDecimal unpaidDays = em.createQuery(
                    "SELECT COALESCE(SUM(l.daysCount), 0) FROM LeaveRequest l " +
                    "WHERE l.empId = :empId AND l.leaveType = 'UNPAID' AND l.status = 'APPROVED' " +
                    "AND l.startDate >= :s AND l.endDate <= :e", BigDecimal.class)
                    .setParameter("empId", emp.getId())
                    .setParameter("s", periodStart)
                    .setParameter("e", periodEnd)
                    .getSingleResult();
            BigDecimal unpaidDeduction = dailyRate.multiply(unpaidDays).setScale(2, RoundingMode.HALF_UP);

            // 3. خصم التأخيرات (ربع يوم عن كل يوم تأخير LATE)
            Long lateCount = em.createQuery(
                    "SELECT COUNT(a) FROM AttendanceLog a " +
                    "WHERE a.empId = :empId AND a.status = 'LATE' AND a.workDate BETWEEN :s AND :e", Long.class)
                    .setParameter("empId", emp.getId())
                    .setParameter("s", periodStart)
                    .setParameter("e", periodEnd)
                    .getSingleResult();
            BigDecimal lateDeduction = dailyRate.multiply(new BigDecimal("0.25"))
                    .multiply(BigDecimal.valueOf(lateCount)).setScale(2, RoundingMode.HALF_UP);

            // 4. الضرائب والتأمينات (18% إجمالي من الأساسي)
            BigDecimal taxAndInsurance = basic.multiply(new BigDecimal("0.18")).setScale(2, RoundingMode.HALF_UP);

            BigDecimal gross = basic.add(allowances);
            BigDecimal net = gross.subtract(unpaidDeduction).subtract(lateDeduction).subtract(taxAndInsurance);

            Payslip slip = new Payslip();
            slip.setRunId(run.getId());
            slip.setEmpId(emp.getId());
            slip.setPayPeriod(payPeriod);
            slip.setBasicSalary(basic);
            slip.setAllowances(allowances);
            slip.setUnpaidLeaveDeduction(unpaidDeduction);
            slip.setLateDeduction(lateDeduction);
            slip.setTaxAndInsurance(taxAndInsurance);
            slip.setNetSalary(net);
            slip.setStatus("DRAFT");
            em.persist(slip);

            sumGross = sumGross.add(gross);
            sumNet = sumNet.add(net);
        }

        run.setTotalGross(sumGross);
        run.setTotalNet(sumNet);
        em.merge(run);

        auditService.log("PAYROLL_RUN", run.getId(), "CALCULATE", username,
                "Generated payroll for " + payPeriod + " (" + activeEmployees.size() + " employees)");
        return run;
    }

    public PayrollRun advanceWorkflow(Long runId, String nextStatus, String username) {
        PayrollRun run = em.find(PayrollRun.class, runId);
        if (run == null) throw new IllegalArgumentException("Payroll run not found");

        run.setStatus(nextStatus);
        if ("APPROVED".equals(nextStatus) || "PAID".equals(nextStatus)) {
            run.setApprovedBy(username);
        }
        em.merge(run);

        // عند الدفع (PAID)، يتم نشر قسائم الرواتب للموظفين (PUBLISHED)
        if ("PAID".equals(nextStatus)) {
            em.createQuery("UPDATE Payslip p SET p.status = 'PUBLISHED' WHERE p.runId = :runId")
              .setParameter("runId", runId)
              .executeUpdate();
        }

        auditService.log("PAYROLL_RUN", runId, nextStatus, username, "Payroll run moved to " + nextStatus);
        return run;
    }

    public List<PayrollRun> getAllRuns() {
        return em.createQuery("SELECT r FROM PayrollRun r ORDER BY r.payPeriod DESC", PayrollRun.class).getResultList();
    }

    public List<Payslip> getPayslipsByRun(Long runId) {
        return em.createQuery("SELECT p FROM Payslip p WHERE p.runId = :runId ORDER BY p.empId", Payslip.class)
                 .setParameter("runId", runId)
                 .getResultList();
    }

    public List<Payslip> getPublishedPayslipsForEmployee(Long empId) {
        return em.createQuery(
                "SELECT p FROM Payslip p WHERE p.empId = :empId AND p.status = 'PUBLISHED' ORDER BY p.payPeriod DESC",
                Payslip.class)
                .setParameter("empId", empId)
                .getResultList();
    }
}