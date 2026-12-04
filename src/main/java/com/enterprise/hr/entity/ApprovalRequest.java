package com.enterprise.hr.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "APPROVAL_REQUESTS")
public class ApprovalRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "REQUEST_ID")
    private Long id;

    @Column(name = "REQUEST_TYPE", nullable = false)
    private String requestType; // LEAVE, SALARY_CHANGE, RECRUITMENT, OFFBOARDING

    @Column(name = "REFERENCE_ID", nullable = false)
    private Long referenceId;

    @Column(name = "REQUESTER_EMP_ID", nullable = false)
    private Long requesterEmpId;

    @Column(name = "APPROVER_EMP_ID", nullable = false)
    private Long approverEmpId;

    @Column(name = "SECOND_APPROVER_EMP_ID")
    private Long secondApproverEmpId;

    @Column(name = "STATUS")
    private String status = "DRAFT"; // DRAFT, SUBMITTED, APPROVED, REJECTED, COMPLETED

    @Column(name = "COMMENTS")
    private String comments;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRequestType() { return requestType; }
    public void setRequestType(String requestType) { this.requestType = requestType; }

    public Long getReferenceId() { return referenceId; }
    public void setReferenceId(Long referenceId) { this.referenceId = referenceId; }

    public Long getRequesterEmpId() { return requesterEmpId; }
    public void setRequesterEmpId(Long requesterEmpId) { this.requesterEmpId = requesterEmpId; }

    public Long getApproverEmpId() { return approverEmpId; }
    public void setApproverEmpId(Long approverEmpId) { this.approverEmpId = approverEmpId; }

    public Long getSecondApproverEmpId() { return secondApproverEmpId; }
    public void setSecondApproverEmpId(Long secondApproverEmpId) { this.secondApproverEmpId = secondApproverEmpId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}