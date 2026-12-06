package com.enterprise.hr.service;

import com.enterprise.hr.entity.Employee;
import com.enterprise.hr.entity.LeaveBalance;
import com.enterprise.hr.entity.LeaveRequest;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Stateless
public class LeaveService {

    @PersistenceContext(unitName = "HrPU")
    private EntityManager em;

    @Inject
    private ApprovalService approvalService;

    @Inject
    private AuditService auditService;

    public LeaveBalance getBalance(Long empId) {
        try {
            return em.createQuery("SELECT b FROM LeaveBalance b WHERE b.empId = :empId", LeaveBalance.class)
                    .setParameter("empId", empId)
                    .getSingleResult();
        } catch (NoResultException e) {
            LeaveBalance newBal = new LeaveBalance();
            newBal.setEmpId(empId);
            em.persist(newBal);
            return newBal;
        }
    }

    public LeaveRequest submitLeave(Long empId, String leaveType, LocalDate start, LocalDate end, String reason) {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }

        long days = ChronoUnit.DAYS.between(start, end) + 1;
        BigDecimal requestedDays = BigDecimal.valueOf(days);

        // 1. فحص الرصيد المتاح (Balance Check)
        LeaveBalance balance = getBalance(empId);
        if ("ANNUAL".equals(leaveType) && balance.getAnnualDays().compareTo(requestedDays) < 0) {
            throw new IllegalArgumentException(
                    "Insufficient annual leave balance. Available: " + balance.getAnnualDays() + " days.");
        }
        if ("SICK".equals(leaveType) && balance.getSickDays().compareTo(requestedDays) < 0) {
            throw new IllegalArgumentException(
                    "Insufficient sick leave balance. Available: " + balance.getSickDays() + " days.");
        }

        // 2. جلب المدير المباشر للموظف
        Employee emp = em.find(Employee.class, empId);
        if (emp == null || emp.getManagerId() == null) {
            throw new IllegalArgumentException("No direct line manager assigned to your profile.");
        }

        // 3. حفظ طلب الإجازة
        LeaveRequest leave = new LeaveRequest();
        leave.setEmpId(empId);
        leave.setLeaveType(leaveType);
        leave.setStartDate(start);
        leave.setEndDate(end);
        leave.setDaysCount(requestedDays);
        leave.setReason(reason);
        leave.setStatus("SUBMITTED");
        em.persist(leave);
        em.flush(); // للحصول على LEAVE_ID فوراً

        // 4. إرسال الطلب لمحرك الموافقات العام للمدير المباشر
        approvalService.submitRequest("LEAVE", leave.getId(), empId, emp.getManagerId(), null);

        auditService.log("LEAVE_REQUEST", leave.getId(), "CREATE", "EMP_" + empId,
                "Requested " + requestedDays + " days (" + leaveType + ") from " + start + " to " + end);

        return leave;
    }

    public void finalizeLeaveDecision(Long leaveId, String decision) {
        LeaveRequest leave = em.find(LeaveRequest.class, leaveId);
        if (leave == null) {
            throw new IllegalArgumentException("Leave request not found for ID: " + leaveId);
        }

        // منع خصم الرصيد مرتين لو الطلب اتوافق عليه قبل كده
        if ("APPROVED".equals(leave.getStatus())) {
            return;
        }

        leave.setStatus(decision);
        em.merge(leave);

        if ("APPROVED".equals(decision)) {
            // التأكد من وجود سجل رصيد للموظف أولاً
            LeaveBalance balance = getBalance(leave.getEmpId());

            if ("ANNUAL".equalsIgnoreCase(leave.getLeaveType())) {
                BigDecimal updatedAnnual = balance.getAnnualDays().subtract(leave.getDaysCount());
                em.createQuery("UPDATE LeaveBalance b SET b.annualDays = :val WHERE b.empId = :empId")
                        .setParameter("val", updatedAnnual)
                        .setParameter("empId", leave.getEmpId())
                        .executeUpdate();
            } else if ("SICK".equalsIgnoreCase(leave.getLeaveType())) {
                BigDecimal updatedSick = balance.getSickDays().subtract(leave.getDaysCount());
                em.createQuery("UPDATE LeaveBalance b SET b.sickDays = :val WHERE b.empId = :empId")
                        .setParameter("val", updatedSick)
                        .setParameter("empId", leave.getEmpId())
                        .executeUpdate();
            }

            auditService.log("LEAVE_BALANCE", leave.getEmpId(), "DEDUCT", "SYSTEM",
                    "Deducted " + leave.getDaysCount() + " days (" + leave.getLeaveType() + ") for Leave #" + leaveId);
        }
        em.flush();
    }

    public List<LeaveRequest> getEmployeeLeaves(Long empId) {
        return em
                .createQuery("SELECT l FROM LeaveRequest l WHERE l.empId = :empId ORDER BY l.createdAt DESC",
                        LeaveRequest.class)
                .setParameter("empId", empId)
                .getResultList();
    }
}