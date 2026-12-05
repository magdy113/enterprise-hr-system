package com.enterprise.hr.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "PERFORMANCE_GOALS")
public class PerformanceGoal {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "GOAL_ID") private Long id;
    @Column(name = "EMP_ID", nullable = false) private Long empId;
    @Column(name = "MANAGER_ID", nullable = false) private Long managerId;
    @Column(name = "REVIEW_CYCLE", nullable = false) private String reviewCycle;
    @Column(name = "GOAL_TITLE", nullable = false) private String goalTitle;
    @Column(name = "SELF_REVIEW") private String selfReview;
    @Column(name = "MANAGER_RATING") private BigDecimal managerRating;
    @Column(name = "STATUS") private String status = "IN_PROGRESS";

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getEmpId() { return empId; }
    public void setEmpId(Long empId) { this.empId = empId; }
    public Long getManagerId() { return managerId; }
    public void setManagerId(Long managerId) { this.managerId = managerId; }
    public String getReviewCycle() { return reviewCycle; }
    public void setReviewCycle(String reviewCycle) { this.reviewCycle = reviewCycle; }
    public String getGoalTitle() { return goalTitle; }
    public void setGoalTitle(String goalTitle) { this.goalTitle = goalTitle; }
    public String getSelfReview() { return selfReview; }
    public void setSelfReview(String selfReview) { this.selfReview = selfReview; }
    public BigDecimal getManagerRating() { return managerRating; }
    public void setManagerRating(BigDecimal managerRating) { this.managerRating = managerRating; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}