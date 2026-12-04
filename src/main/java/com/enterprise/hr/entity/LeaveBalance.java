package com.enterprise.hr.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "LEAVE_BALANCES")
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "BALANCE_ID")
    private Long id;

    @Column(name = "EMP_ID", nullable = false, unique = true)
    private Long empId;

    @Column(name = "ANNUAL_DAYS")
    private BigDecimal annualDays = new BigDecimal("21.0");

    @Column(name = "SICK_DAYS")
    private BigDecimal sickDays = new BigDecimal("10.0");

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getEmpId() { return empId; }
    public void setEmpId(Long empId) { this.empId = empId; }

    public BigDecimal getAnnualDays() { return annualDays; }
    public void setAnnualDays(BigDecimal annualDays) { this.annualDays = annualDays; }

    public BigDecimal getSickDays() { return sickDays; }
    public void setSickDays(BigDecimal sickDays) { this.sickDays = sickDays; }
}