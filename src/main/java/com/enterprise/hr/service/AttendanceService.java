package com.enterprise.hr.service;

import com.enterprise.hr.entity.AttendanceLog;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Stateless
public class AttendanceService {

    @PersistenceContext(unitName = "HrPU")
    private EntityManager em;

    @Inject
    private AuditService auditService;

    public AttendanceLog checkIn(Long empId) {
        LocalDate today = LocalDate.now();

        // 1. فحص هل الموظف في إجازة معتمدة اليوم؟
        List<com.enterprise.hr.entity.LeaveRequest> activeLeaves = em.createQuery(
                "SELECT l FROM LeaveRequest l WHERE l.empId = :empId AND l.status = 'APPROVED' " +
                "AND :today BETWEEN l.startDate AND l.endDate", com.enterprise.hr.entity.LeaveRequest.class)
                .setParameter("empId", empId)
                .setParameter("today", today)
                .getResultList();

        if (!activeLeaves.isEmpty()) {
            com.enterprise.hr.entity.LeaveRequest leave = activeLeaves.get(0);
            throw new IllegalStateException(
                "Cannot check in: You are on approved " + leave.getLeaveType() +
                " leave (" + leave.getStartDate() + " to " + leave.getEndDate() + ")."
            );
        }

        // 2. فحص هل سجل حضور اليوم بالفعل؟
        AttendanceLog existing = findByEmpAndDate(empId, today);
        if (existing != null) {
            throw new IllegalStateException("You have already checked in today at " + existing.getCheckIn().toLocalTime().withNano(0));
        }

        LocalDateTime now = LocalDateTime.now();
        AttendanceLog log = new AttendanceLog();
        log.setEmpId(empId);
        log.setWorkDate(today);
        log.setCheckIn(now);

        if (now.toLocalTime().isAfter(LocalTime.of(9, 15))) {
            log.setStatus("LATE");
            log.setNotes("Late arrival (after 09:15)");
        } else {
            log.setStatus("PRESENT");
        }

        em.persist(log);
        auditService.log("ATTENDANCE", log.getId(), "CHECK_IN", "EMP_" + empId, "Checked in at " + now.toLocalTime().withNano(0));
        return log;
    }

    public AttendanceLog checkOut(Long empId) {
        LocalDate today = LocalDate.now();
        AttendanceLog log = findByEmpAndDate(empId, today);
        if (log == null) {
            throw new IllegalStateException("No check-in record found for today.");
        }
        if (log.getCheckOut() != null) {
            throw new IllegalStateException("You have already checked out today at " + log.getCheckOut().toLocalTime().withNano(0));
        }

        LocalDateTime now = LocalDateTime.now();
        log.setCheckOut(now);

        long minutes = Duration.between(log.getCheckIn(), now).toMinutes();
        BigDecimal hours = BigDecimal.valueOf(minutes / 60.0).setScale(2, RoundingMode.HALF_UP);
        log.setWorkedHours(hours);

        em.merge(log);
        auditService.log("ATTENDANCE", log.getId(), "CHECK_OUT", "EMP_" + empId, "Checked out. Worked hours: " + hours);
        return log;
    }

    public List<AttendanceLog> getEmployeeAttendance(Long empId) {
        return em.createQuery("SELECT a FROM AttendanceLog a WHERE a.empId = :empId ORDER BY a.workDate DESC", AttendanceLog.class)
                 .setParameter("empId", empId)
                 .setMaxResults(30)
                 .getResultList();
    }
    

    private AttendanceLog findByEmpAndDate(Long empId, LocalDate date) {
        try {
            return em.createQuery("SELECT a FROM AttendanceLog a WHERE a.empId = :empId AND a.workDate = :dt", AttendanceLog.class)
                     .setParameter("empId", empId)
                     .setParameter("dt", date)
                     .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}