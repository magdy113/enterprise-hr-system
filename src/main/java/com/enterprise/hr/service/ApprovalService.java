package com.enterprise.hr.service;

import com.enterprise.hr.entity.ApprovalRequest;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.util.List;

@Stateless
public class ApprovalService {

    @PersistenceContext(unitName = "HrPU")
    private EntityManager em;

    @Inject
    private AuditService auditService;

    public ApprovalRequest submitRequest(String type, Long refId, Long requesterId, Long approverId, Long secondApproverId) {
        if (requesterId.equals(approverId)) {
            throw new IllegalArgumentException("Security Rule Violation: No one can approve their own request.");
        }
        if ("SALARY_CHANGE".equals(type) && secondApproverId == null) {
            throw new IllegalArgumentException("Security Rule Violation: Salary and bank changes require a second approver.");
        }

        ApprovalRequest req = new ApprovalRequest();
        req.setRequestType(type);
        req.setReferenceId(refId);
        req.setRequesterEmpId(requesterId);
        req.setApproverEmpId(approverId);
        req.setSecondApproverEmpId(secondApproverId);
        req.setStatus("SUBMITTED");
        em.persist(req);

        auditService.log("APPROVAL_REQUEST", req.getId(), "SUBMIT", "EMP_" + requesterId,
                "Submitted " + type + " request for Ref ID " + refId);
        return req;
    }

    public ApprovalRequest decide(Long requestId, Long actingEmpId, String decision, String comment) {
        ApprovalRequest req = em.find(ApprovalRequest.class, requestId);
        if (req == null) {
            throw new IllegalArgumentException("Request not found.");
        }
        if (req.getRequesterEmpId().equals(actingEmpId)) {
            throw new IllegalArgumentException("Security Rule Violation: Cannot approve or reject your own request.");
        }

        // VALID decisions: APPROVED, REJECTED, RETURNED (back to DRAFT)
        if ("RETURNED".equals(decision)) {
            req.setStatus("DRAFT");
        } else {
            req.setStatus(decision);
        }
        req.setComments(comment);
        req.setUpdatedAt(LocalDateTime.now());
        em.merge(req);

        auditService.log("APPROVAL_REQUEST", req.getId(), decision, "EMP_" + actingEmpId,
                "Decision: " + decision + " | Comment: " + comment);
        return req;
    }

    public List<ApprovalRequest> getPendingForApprover(Long approverEmpId) {
        return em.createQuery(
                "SELECT r FROM ApprovalRequest r WHERE (r.approverEmpId = :id OR r.secondApproverEmpId = :id) AND r.status = 'SUBMITTED'",
                ApprovalRequest.class)
                .setParameter("id", approverEmpId)
                .getResultList();
    }
}