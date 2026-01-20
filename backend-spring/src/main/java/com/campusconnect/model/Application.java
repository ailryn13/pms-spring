package com.campusconnect.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Application Entity as per PRD specification.
 * 
 * Represents a student's application to a job drive.
 * Includes ATS score from resume parsing.
 */
@Entity
@Table(name = "applications", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "job_drive_id"}),
    indexes = {
        @Index(name = "idx_app_student", columnList = "student_id"),
        @Index(name = "idx_app_job", columnList = "job_drive_id"),
        @Index(name = "idx_app_status", columnList = "status"),
        @Index(name = "idx_app_college_id", columnList = "college_id")
    }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Application {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_drive_id", nullable = false)
    private JobDrive jobDrive;
    
    @Column(name = "applied_at", nullable = false)
    private LocalDateTime appliedAt;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ApplicationStatus status = ApplicationStatus.APPLIED;
    
    /**
     * ATS Score - Result of resume keyword matching
     * Score 0-100 based on keyword matches with job description
     */
    @Column(name = "ats_score")
    @Builder.Default
    private Integer atsScore = 0;
    
    @Column(name = "ats_keywords_matched", length = 1000)
    private String atsKeywordsMatched;
    
    @Column(name = "resume_snapshot_url", length = 500)
    private String resumeSnapshotUrl;
    
    @Column(name = "admin_notes", length = 1000)
    private String adminNotes;
    
    /**
     * Tenant Key - CRITICAL for multi-tenancy
     */
    @Column(name = "college_id", nullable = false, length = 50)
    private String collegeId;
    
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum ApplicationStatus {
        APPLIED,
        UNDER_REVIEW,
        SHORTLISTED,
        INTERVIEWED,
        SELECTED,
        REJECTED,
        OFFERED,
        PLACED
    }
    
    @PrePersist
    protected void onCreate() {
        if (appliedAt == null) {
            appliedAt = LocalDateTime.now();
        }
    }
}
