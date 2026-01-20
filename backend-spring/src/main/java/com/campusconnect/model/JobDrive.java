package com.campusconnect.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JobDrive Entity as per PRD specification.
 * 
 * Represents a placement drive/job posting with eligibility criteria.
 */
@Entity
@Table(name = "job_drives", indexes = {
    @Index(name = "idx_job_college_id", columnList = "college_id"),
    @Index(name = "idx_job_status", columnList = "status"),
    @Index(name = "idx_job_deadline", columnList = "registration_deadline")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobDrive {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Company name is required")
    @Column(name = "company_name", nullable = false, length = 200)
    private String companyName;
    
    @Column(name = "company_logo_url", length = 500)
    private String companyLogoUrl;
    
    @Column(name = "company_website", length = 300)
    private String companyWebsite;
    
    @NotBlank(message = "Job title is required")
    @Column(name = "job_title", nullable = false, length = 200)
    private String jobTitle;
    
    @Column(name = "job_description", columnDefinition = "TEXT")
    private String jobDescription;
    
    @Column(length = 150)
    private String location;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "job_type", length = 30)
    @Builder.Default
    private JobType jobType = JobType.FULL_TIME;
    
    @DecimalMin(value = "0.0")
    @Column(name = "salary", precision = 15, scale = 2)
    private BigDecimal salary;
    
    @Column(name = "currency", length = 10)
    @Builder.Default
    private String currency = "INR";
    
    // Eligibility Criteria as per PRD - using BigDecimal for precision
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "100.0")
    @Column(name = "criteria_10th", precision = 5, scale = 2)
    private BigDecimal criteria10th;
    
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "100.0")
    @Column(name = "criteria_12th", precision = 5, scale = 2)
    private BigDecimal criteria12th;
    
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "10.0")
    @Column(name = "criteria_cgpa", precision = 4, scale = 2)
    private BigDecimal criteriaCgpa;
    
    @Min(value = 0)
    @Column(name = "max_active_backlogs")
    @Builder.Default
    private Integer maxActiveBacklogs = 0;
    
    @Min(value = 0)
    @Column(name = "max_history_backlogs")
    private Integer maxHistoryBacklogs;
    
    /**
     * Eligible branches stored as comma-separated values
     * Example: "CSE,ECE,IT,EEE"
     */
    @Column(name = "eligible_branches", length = 500)
    private String eligibleBranches;
    
    /**
     * Eligible genders stored as comma-separated values
     * Example: "MALE,FEMALE,OTHER"
     */
    @Column(name = "eligible_genders", length = 100)
    private String eligibleGenders;
    
    /**
     * Drive type (NORMAL, DREAM, SUPER_DREAM)
     */
    @Column(name = "drive_type", length = 20)
    @Builder.Default
    private String driveType = "NORMAL";
    
    @Column(name = "registration_deadline")
    private LocalDateTime registrationDeadline;
    
    @Column(name = "drive_date")
    private LocalDate driveDate;
    
    @Column(name = "drive_link", length = 500)
    private String driveLink;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private JobStatus status = JobStatus.OPEN;
    
    @Column(name = "application_count")
    @Builder.Default
    private Integer applicationCount = 0;
    
    @Column(name = "created_by", nullable = false)
    private Long createdBy;
    
    /**
     * Tenant Key - CRITICAL for multi-tenancy
     */
    @NotBlank(message = "College ID is required")
    @Column(name = "college_id", nullable = false, length = 50)
    private String collegeId;
    
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum JobType {
        FULL_TIME,
        INTERNSHIP,
        PART_TIME,
        CONTRACT
    }
    
    public enum JobStatus {
        DRAFT,
        OPEN,
        CLOSED,
        CANCELLED
    }
    
    /**
     * Get eligible branches as a list
     */
    public List<String> getEligibleBranchesList() {
        if (eligibleBranches == null || eligibleBranches.isBlank()) {
            return new ArrayList<>();
        }
        return List.of(eligibleBranches.split(","));
    }
    
    /**
     * Set eligible branches from a list
     */
    public void setEligibleBranchesList(List<String> branches) {
        if (branches == null || branches.isEmpty()) {
            this.eligibleBranches = null;
        } else {
            this.eligibleBranches = String.join(",", branches);
        }
    }
    
    /**
     * Get eligible genders as a list
     */
    public List<String> getEligibleGendersList() {
        if (eligibleGenders == null || eligibleGenders.isBlank()) {
            return new ArrayList<>();
        }
        return List.of(eligibleGenders.split(","));
    }
    
    // Eligibility getters with consistent naming
    public BigDecimal getMinCgpa() {
        return criteriaCgpa;
    }
    
    public BigDecimal getMinPercentage() {
        return criteria12th;
    }
    
    public Integer getMaxBacklogs() {
        return maxActiveBacklogs;
    }
}
