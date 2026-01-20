package com.campusconnect.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Assessment/Test Entity for the Proctoring module.
 */
@Entity
@Table(name = "tests", indexes = {
    @Index(name = "idx_test_college_id", columnList = "college_id"),
    @Index(name = "idx_test_status", columnList = "status")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Test {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    /**
     * Duration in minutes - Server-side enforcement
     */
    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;
    
    @Column(name = "total_marks", nullable = false)
    private Integer totalMarks;
    
    @Column(name = "passing_marks")
    private Integer passingMarks;
    
    /**
     * Maximum allowed tab switches before disqualification
     */
    @Column(name = "max_tab_switches", nullable = false)
    @Builder.Default
    private Integer maxTabSwitches = 3;
    
    @Column(name = "allow_copy_paste", nullable = false)
    @Builder.Default
    private Boolean allowCopyPaste = false;
    
    @Column(name = "require_fullscreen", nullable = false)
    @Builder.Default
    private Boolean requireFullscreen = true;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_drive_id")
    private JobDrive jobDrive;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private TestStatus status = TestStatus.DRAFT;
    
    @Column(name = "start_time")
    private LocalDateTime startTime;
    
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    @Column(name = "created_by", nullable = false)
    private Long createdBy;
    
    @Column(name = "college_id", nullable = false, length = 50)
    private String collegeId;
    
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    public enum TestStatus {
        DRAFT,
        SCHEDULED,
        ACTIVE,
        COMPLETED,
        CANCELLED
    }
}
