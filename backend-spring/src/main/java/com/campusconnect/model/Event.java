package com.campusconnect.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Event Entity
 * 
 * Placement events, interviews, workshops, etc.
 */
@Entity
@Table(name = "events", indexes = {
        @Index(name = "idx_event_college", columnList = "college_id"),
        @Index(name = "idx_event_type", columnList = "event_type"),
        @Index(name = "idx_event_start_date", columnList = "start_date"),
        @Index(name = "idx_event_status", columnList = "status")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "college_id", nullable = false, length = 50)
    private String collegeId;

    @NotBlank(message = "Event title is required")
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String title;

    @NotBlank(message = "Event description is required")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30)
    private EventType eventType;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;

    @Column(name = "is_all_day")
    @Builder.Default
    private Boolean isAllDay = false;

    // Location
    @Enumerated(EnumType.STRING)
    @Column(name = "location_type", length = 10)
    @Builder.Default
    private LocationType locationType = LocationType.PHYSICAL;

    @Column(length = 200)
    private String venue;

    @Column(length = 100)
    private String room;

    @Column(length = 100)
    private String building;

    @Column(name = "online_link")
    private String onlineLink;

    @Column(length = 50)
    private String platform;

    // Related entities
    @Column(name = "related_job_id")
    private Long relatedJobId;

    @Column(name = "related_drive_id")
    private Long relatedDriveId;

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "company_logo_url")
    private String companyLogoUrl;

    // Target audience
    @Enumerated(EnumType.STRING)
    @Column(name = "target_audience", length = 30)
    @Builder.Default
    private EventTargetAudience targetAudience = EventTargetAudience.ALL_STUDENTS;

    @ElementCollection
    @CollectionTable(name = "event_target_branches", joinColumns = @JoinColumn(name = "event_id"))
    @Column(name = "branch")
    @Builder.Default
    private List<String> targetBranches = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "event_target_years", joinColumns = @JoinColumn(name = "event_id"))
    @Column(name = "\"year\"")
    @Builder.Default
    private List<Integer> targetYears = new ArrayList<>();

    @Column(name = "min_cgpa", precision = 3, scale = 2)
    private BigDecimal minCgpa;

    @Column(name = "max_backlogs")
    private Integer maxBacklogs;

    // Capacity and registration
    private Integer capacity;

    @Column(name = "registration_required")
    @Builder.Default
    private Boolean registrationRequired = false;

    @Column(name = "registration_deadline")
    private LocalDateTime registrationDeadline;

    @Column(name = "registered_count")
    @Builder.Default
    private Integer registeredCount = 0;

    // Status and visibility
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EventStatus status = EventStatus.SCHEDULED;

    @Column(name = "is_published")
    @Builder.Default
    private Boolean isPublished = false;

    @Column(length = 10)
    @Builder.Default
    private String color = "#3B82F6";

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    @Builder.Default
    private Priority priority = Priority.MEDIUM;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_by_id", nullable = false)
    private Long createdById;

    @Column(name = "created_by_name")
    private String createdByName;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum EventType {
        PRE_PLACEMENT_TALK, APTITUDE_TEST, TECHNICAL_INTERVIEW,
        HR_INTERVIEW, GROUP_DISCUSSION, CODING_TEST, WORKSHOP,
        SEMINAR, DEADLINE, ORIENTATION, RESULT_ANNOUNCEMENT,
        DOCUMENT_VERIFICATION, OTHER
    }

    public enum LocationType {
        PHYSICAL, ONLINE, HYBRID
    }

    public enum EventTargetAudience {
        ALL_STUDENTS, ELIGIBLE_STUDENTS, APPLIED_STUDENTS,
        SHORTLISTED_STUDENTS, SPECIFIC_STUDENTS, STAFF_ONLY
    }

    public enum EventStatus {
        SCHEDULED, ONGOING, COMPLETED, CANCELLED, POSTPONED
    }

    public enum Priority {
        LOW, MEDIUM, HIGH, URGENT
    }
}
