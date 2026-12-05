package com.enterprise.hr.service;

import com.enterprise.hr.entity.*;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Stateless
public class TalentLifecycleService {

    @PersistenceContext(unitName = "HrPU")
    private EntityManager em;

    @Inject
    private AuditService auditService;

    // --- 1. Recruitment & Automated Onboarding ---
    public JobRequisition createRequisition(String title, Long deptId, Long requesterEmpId, BigDecimal salary) {
        JobRequisition req = new JobRequisition();
        req.setJobTitle(title);
        req.setDeptId(deptId);
        req.setRequestedByEmpId(requesterEmpId);
        req.setProposedSalary(salary);
        req.setStatus("APPROVED"); // اختصاراً للدورة، أو يمكن ربطها بـ ApprovalService
        em.persist(req);
        auditService.log("JOB_REQUISITION", req.getId(), "CREATE", "EMP_" + requesterEmpId, "Opened job: " + title);
        return req;
    }

    public List<JobRequisition> getAllRequisitions() {
        return em.createQuery("SELECT j FROM JobRequisition j ORDER BY j.createdAt DESC", JobRequisition.class).getResultList();
    }

    public Candidate addCandidate(Long reqId, String fullName, String email) {
        Candidate c = new Candidate();
        c.setReqId(reqId);
        c.setFullName(fullName);
        c.setEmail(email);
        c.setStage("APPLIED");
        em.persist(c);
        auditService.log("CANDIDATE", c.getId(), "APPLY", "HR", "Candidate added: " + fullName);
        return c;
    }

    public List<Candidate> getAllCandidates() {
        return em.createQuery("SELECT c FROM Candidate c ORDER BY c.createdAt DESC", Candidate.class).getResultList();
    }

    public Candidate hireCandidate(Long candId, String username) {
        Candidate c = em.find(Candidate.class, candId);
        if (c == null) throw new IllegalArgumentException("Candidate not found");
        if ("HIRED".equals(c.getStage())) throw new IllegalStateException("Candidate already hired");

        JobRequisition req = em.find(JobRequisition.class, c.getReqId());
        Department dept = em.find(Department.class, req.getDeptId());
        Employee manager = em.find(Employee.class, req.getRequestedByEmpId());

        // 1. إنشاء سجل الموظف أوتوماتيك (Onboarding)
        Employee newEmp = new Employee();
        newEmp.setFullName(c.getFullName());
        newEmp.setEmail(c.getEmail());
        newEmp.setJobTitle(req.getJobTitle());
        newEmp.setSalary(req.getProposedSalary());
        newEmp.setDepartment(dept);
        newEmp.setManager(manager);
        newEmp.setStatus("ACTIVE");
        em.persist(newEmp);
        em.flush();

        // 2. إنشاء رصيد الإجازات
        LeaveBalance bal = new LeaveBalance();
        bal.setEmpId(newEmp.getId());
        em.persist(bal);

        // 3. إنشاء حساب دخول للموظف الجديد
        String generatedUser = c.getEmail().split("@")[0].toLowerCase();
        AppUser appUser = new AppUser();
        appUser.setUsername(generatedUser);
        appUser.setPassword("123456");
        appUser.setFullName(c.getFullName());
        appUser.setRole("EMPLOYEE");
        appUser.setEmpId(newEmp.getId());
        appUser.setIsActive(1);
        em.persist(appUser);

        c.setStage("HIRED");
        req.setStatus("FILLED");
        em.merge(c);
        em.merge(req);

        auditService.log("ONBOARDING", newEmp.getId(), "HIRED", username,
                "Onboarded " + c.getFullName() + " | Username: " + generatedUser);
        return c;
    }

    // --- 2. Performance Management ---
    public PerformanceGoal assignGoal(Long empId, Long managerId, String cycle, String title) {
        PerformanceGoal goal = new PerformanceGoal();
        goal.setEmpId(empId);
        goal.setManagerId(managerId);
        goal.setReviewCycle(cycle);
        goal.setGoalTitle(title);
        em.persist(goal);
        auditService.log("PERFORMANCE_GOAL", goal.getId(), "ASSIGN", "EMP_" + managerId, "Goal assigned to EMP_" + empId);
        return goal;
    }

    public PerformanceGoal submitSelfReview(Long goalId, String reviewText) {
        PerformanceGoal g = em.find(PerformanceGoal.class, goalId);
        if (g == null) throw new IllegalArgumentException("Goal not found");
        g.setSelfReview(reviewText);
        g.setStatus("SELF_SUBMITTED");
        em.merge(g);
        return g;
    }

    public PerformanceGoal rateGoal(Long goalId, BigDecimal rating) {
        PerformanceGoal g = em.find(PerformanceGoal.class, goalId);
        if (g == null) throw new IllegalArgumentException("Goal not found");
        g.setManagerRating(rating);
        g.setStatus("COMPLETED");
        em.merge(g);
        return g;
    }

    public List<PerformanceGoal> getEmployeeGoals(Long empId) {
        return em.createQuery("SELECT g FROM PerformanceGoal g WHERE g.empId = :id ORDER BY g.id DESC", PerformanceGoal.class)
                 .setParameter("id", empId).getResultList();
    }

    public List<PerformanceGoal> getManagerGoals(Long managerId) {
        return em.createQuery("SELECT g FROM PerformanceGoal g WHERE g.managerId = :id ORDER BY g.id DESC", PerformanceGoal.class)
                 .setParameter("id", managerId).getResultList();
    }

    // --- 3. Offboarding & Automated Access Revocation ---
    public OffboardingRequest submitResignation(Long empId, String reason, LocalDate lastDay) {
        OffboardingRequest exit = new OffboardingRequest();
        exit.setEmpId(empId);
        exit.setReason(reason);
        exit.setLastWorkingDay(lastDay);
        exit.setStatus("SUBMITTED");
        em.persist(exit);
        auditService.log("OFFBOARDING", exit.getId(), "RESIGN_SUBMIT", "EMP_" + empId, "Last working day: " + lastDay);
        return exit;
    }

    public List<OffboardingRequest> getAllOffboardings() {
        return em.createQuery("SELECT o FROM OffboardingRequest o ORDER BY o.createdAt DESC", OffboardingRequest.class).getResultList();
    }

    public OffboardingRequest completeOffboarding(Long exitId, String hrUsername) {
        OffboardingRequest exit = em.find(OffboardingRequest.class, exitId);
        if (exit == null) throw new IllegalArgumentException("Exit request not found");

        exit.setAssetsReturned(1);
        exit.setStatus("COMPLETED");
        em.merge(exit);

        // 1. تحديث حالة الموظف إلى INACTIVE
        Employee emp = em.find(Employee.class, exit.getEmpId());
        if (emp != null) {
            emp.setStatus("INACTIVE");
            em.merge(emp);
        }

        // 2. إيقاف حساب الدخول فوراً (Security Rule: Leaver accounts disabled)
        em.createQuery("UPDATE AppUser u SET u.isActive = 0 WHERE u.empId = :empId")
          .setParameter("empId", exit.getEmpId())
          .executeUpdate();

        auditService.log("OFFBOARDING", exitId, "COMPLETED", hrUsername,
                "Cleared assets & disabled login access for EMP_" + exit.getEmpId());
        return exit;
    }
}