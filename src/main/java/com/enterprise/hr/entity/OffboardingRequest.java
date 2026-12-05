package com.enterprise.hr.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "OFFBOARDING_REQUESTS")
public class OffboardingRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "EXIT_ID") private Long id;
    @Column(name = "EMP_ID", nullable = false) private Long empId;
    @Column(name = "REASON") private String reason;
    @Column(name = "LAST_WORKING_DAY", nullable = false) private LocalDate lastWorkingDay;
    @Column(name = "ASSETS_RETURNED") private Integer assetsReturned = 0;
    @Column(name = "STATUS") private String status = "SUBMITTED";
    @Column(name = "CREATED_AT") private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getEmpId() { return empId; }
    public void setEmpId(Long empId) { this.empId = empId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public LocalDate getLastWorkingDay() { return lastWorkingDay; }
    public void setLastWorkingDay(LocalDate lastWorkingDay) { this.lastWorkingDay = lastWorkingDay; }
    public Integer getAssetsReturned() { return assetsReturned; }
    public void setAssetsReturned(Integer assetsReturned) { this.assetsReturned = assetsReturned; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}