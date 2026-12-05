package com.enterprise.hr.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "PAYSLIPS")
public class Payslip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PAYSLIP_ID")
    private Long id;

    @Column(name = "RUN_ID", nullable = false)
    private Long runId;

    @Column(name = "EMP_ID", nullable = false)
    private Long empId;

    @Column(name = "PAY_PERIOD", nullable = false)
    private String payPeriod;

    @Column(name = "BASIC_SALARY", nullable = false)
    private BigDecimal basicSalary;

    @Column(name = "ALLOWANCES")
    private BigDecimal allowances;

    @Column(name = "UNPAID_LEAVE_DEDUCTION")
    private BigDecimal unpaidLeaveDeduction;

    @Column(name = "LATE_DEDUCTION")
    private BigDecimal lateDeduction;

    @Column(name = "TAX_AND_INSURANCE")
    private BigDecimal taxAndInsurance;

    @Column(name = "NET_SALARY", nullable = false)
    private BigDecimal netSalary;

    @Column(name = "STATUS")
    private String status = "DRAFT"; // DRAFT, PUBLISHED

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getRunId() { return runId; }
    public void setRunId(Long runId) { this.runId = runId; }

    public Long getEmpId() { return empId; }
    public void setEmpId(Long empId) { this.empId = empId; }

    public String getPayPeriod() { return payPeriod; }
    public void setPayPeriod(String payPeriod) { this.payPeriod = payPeriod; }

    public BigDecimal getBasicSalary() { return basicSalary; }
    public void setBasicSalary(BigDecimal basicSalary) { this.basicSalary = basicSalary; }

    public BigDecimal getAllowances() { return allowances; }
    public void setAllowances(BigDecimal allowances) { this.allowances = allowances; }

    public BigDecimal getUnpaidLeaveDeduction() { return unpaidLeaveDeduction; }
    public void setUnpaidLeaveDeduction(BigDecimal unpaidLeaveDeduction) { this.unpaidLeaveDeduction = unpaidLeaveDeduction; }

    public BigDecimal getLateDeduction() { return lateDeduction; }
    public void setLateDeduction(BigDecimal lateDeduction) { this.lateDeduction = lateDeduction; }

    public BigDecimal getTaxAndInsurance() { return taxAndInsurance; }
    public void setTaxAndInsurance(BigDecimal taxAndInsurance) { this.taxAndInsurance = taxAndInsurance; }

    public BigDecimal getNetSalary() { return netSalary; }
    public void setNetSalary(BigDecimal netSalary) { this.netSalary = netSalary; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}