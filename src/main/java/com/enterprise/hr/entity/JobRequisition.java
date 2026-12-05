package com.enterprise.hr.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "JOB_REQUISITIONS")
public class JobRequisition {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "REQ_ID") private Long id;
    @Column(name = "JOB_TITLE", nullable = false) private String jobTitle;
    @Column(name = "DEPT_ID", nullable = false) private Long deptId;
    @Column(name = "REQUESTED_BY_EMP_ID", nullable = false) private Long requestedByEmpId;
    @Column(name = "PROPOSED_SALARY", nullable = false) private BigDecimal proposedSalary;
    @Column(name = "STATUS") private String status = "SUBMITTED";
    @Column(name = "CREATED_AT") private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public Long getDeptId() { return deptId; }
    public void setDeptId(Long deptId) { this.deptId = deptId; }
    public Long getRequestedByEmpId() { return requestedByEmpId; }
    public void setRequestedByEmpId(Long requestedByEmpId) { this.requestedByEmpId = requestedByEmpId; }
    public BigDecimal getProposedSalary() { return proposedSalary; }
    public void setProposedSalary(BigDecimal proposedSalary) { this.proposedSalary = proposedSalary; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}