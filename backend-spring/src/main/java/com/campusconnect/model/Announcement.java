package com.campusconnect.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Announcement Entity
 * 
 * System-wide and targeted announcements for students
 */
@Entity
@Table(name = "announcements", indexes = {
        @Index(name = "idx_announcement_college", columnList = "college_id"),
        @Index(name = "idx_announcement_published", columnList = "is_published"),
        @Index(name = "idx_announcement_pinned", columnList = "is_pinned"),
        @Index(name = "idx_announcement_created", columnList = "created_at")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Announcement title is required")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "Announcement content is required")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "college_id", nullable = false, length = 50)
    private String collegeId;

    @Column(name = "created_by_id", nullable = false)
    private Long createdById;

    @Column(name = "created_by_name")
    private String createdByName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AnnouncementType type = AnnouncementType.GENERAL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private Priority priority = Priority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_audience", nullable = false, length = 30)
    @Builder.Default
    private TargetAudience targetAudience = TargetAudience.ALL;

    @ElementCollection
    @CollectionTable(name = "announcement_target_branches", joinColumns = @JoinColumn(name = "announcement_id"))
    @Column(name = "branch")
    @Builder.Default
    private List<String> targetBranches = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "announcement_target_years", joinColumns = @JoinColumn(name = "announcement_id"))
    @Column(name = "\"year\"")
    @Builder.Default
    private List<Integer> targetYears = new ArrayList<>();

    @Column(name = "is_published", nullable = false)
    @Builder.Default
    private Boolean isPublished = false;

    @Column(name = "publish_date")
    private LocalDateTime publishDate;

    @Column(name = "expiry_date")
    private LocalDateTime expiryDate;

    @Column(name = "is_pinned", nullable = false)
    @Builder.Default
    private Boolean isPinned = false;

    @Column(name = "related_job_id")
    private Long relatedJobId;

    @Column(name = "related_drive_id")
    private Long relatedDriveId;

    @Column(nullable = false)
    @Builder.Default
    private Integer views = 0;

    @Column(name = "send_email_notification")
    @Builder.Default
    private Boolean sendEmailNotification = false;

    @Column(name = "email_sent")
    @Builder.Default
    private Boolean emailSent = false;

    @Column(name = "email_sent_at")
    private LocalDateTime emailSentAt;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Check if announcement is currently active
     */
    public boolean isActive() {
        LocalDateTime now = LocalDateTime.now();
        if (!isPublished)
            return false;
        if (publishDate != null && now.isBefore(publishDate))
            return false;
        if (expiryDate != null && now.isAfter(expiryDate))
            return false;
        return true;
    }

    public enum AnnouncementType {
        GENERAL, PLACEMENT, JOB, EVENT, URGENT, MAINTENANCE
    }

    public enum Priority {
        LOW, MEDIUM, HIGH, URGENT
    }

    public enum TargetAudience {
        ALL, STUDENTS, PLACED_STUDENTS, UNPLACED_STUDENTS, SPECIFIC_BRANCH, SPECIFIC_YEAR
    }
}
