package com.campusconnect.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * TestAttempt Entity as per PRD specification.
 * 
 * Tracks student's assessment attempt with proctoring data.
 * Used for the Proctoring module (Module B in PRD).
 */
@Entity
@Table(name = "test_attempts", indexes = {
    @Index(name = "idx_attempt_student", columnList = "student_id"),
    @Index(name = "idx_attempt_test", columnList = "test_id"),
    @Index(name = "idx_attempt_college_id", columnList = "college_id")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestAttempt {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @Column(name = "test_id", nullable = false)
    private Long testId;
    
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;
    
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;
    
    /**
     * Tab switch counter - Key proctoring metric
     * If tab_switch_count >= 3, auto-disqualify
     */
    @Column(name = "tab_switch_count", nullable = false)
    @Builder.Default
    private Integer tabSwitchCount = 0;
    
    @Column(name = "copy_paste_attempts", nullable = false)
    @Builder.Default
    private Integer copyPasteAttempts = 0;
    
    @Column(name = "right_click_attempts", nullable = false)
    @Builder.Default
    private Integer rightClickAttempts = 0;
    
    @Column(name = "fullscreen_exits", nullable = false)
    @Builder.Default
    private Integer fullscreenExits = 0;
    
    /**
     * Disqualification flag - Set when violations exceed threshold
     */
    @Column(name = "is_disqualified", nullable = false)
    @Builder.Default
    private Boolean isDisqualified = false;
    
    @Column(name = "disqualification_reason", length = 500)
    private String disqualificationReason;
    
    @Column(name = "score")
    private Integer score;
    
    @Column(name = "max_score")
    private Integer maxScore;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "attempt_status", nullable = false, length = 20)
    @Builder.Default
    private AttemptStatus attemptStatus = AttemptStatus.IN_PROGRESS;
    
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
    
    public enum AttemptStatus {
        NOT_STARTED,
        IN_PROGRESS,
        SUBMITTED,
        AUTO_SUBMITTED,
        DISQUALIFIED,
        EVALUATED
    }
    
    /**
     * Record a tab switch violation
     */
    public void recordTabSwitch() {
        this.tabSwitchCount++;
        if (this.tabSwitchCount >= 3) {
            this.isDisqualified = true;
            this.disqualificationReason = "Exceeded tab switch limit (3 or more tab switches detected)";
            this.attemptStatus = AttemptStatus.DISQUALIFIED;
        }
    }
    
    /**
     * Check if student can continue the test
     */
    public boolean canContinue() {
        return !isDisqualified && attemptStatus == AttemptStatus.IN_PROGRESS;
    }
}
