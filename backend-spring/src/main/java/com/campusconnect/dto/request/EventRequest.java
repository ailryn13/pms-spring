package com.campusconnect.dto.request;

import com.campusconnect.model.Event.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventRequest {
    
    @NotBlank(message = "Event title is required")
    private String title;
    
    @NotBlank(message = "Event description is required")
    private String description;
    
    @NotNull(message = "Event type is required")
    private EventType eventType;
    
    @NotNull(message = "Start date is required")
    private LocalDateTime startDate;
    
    @NotNull(message = "End date is required")
    private LocalDateTime endDate;
    
    @Builder.Default
    private Boolean isAllDay = false;
    
    // Location
    @Builder.Default
    private LocationType locationType = LocationType.PHYSICAL;
    private String venue;
    private String room;
    private String building;
    private String onlineLink;
    private String platform;
    
    // Related entities
    private Long relatedJobId;
    private Long relatedDriveId;
    private String companyName;
    private String companyLogoUrl;
    
    // Target audience
    @Builder.Default
    private EventTargetAudience targetAudience = EventTargetAudience.ALL_STUDENTS;
    private List<String> targetBranches;
    private List<Integer> targetYears;
    private BigDecimal minCgpa;
    private Integer maxBacklogs;
    
    // Capacity and registration
    private Integer capacity;
    @Builder.Default
    private Boolean registrationRequired = false;
    private LocalDateTime registrationDeadline;
    
    // Status and visibility
    @Builder.Default
    private EventStatus status = EventStatus.SCHEDULED;
    @Builder.Default
    private Boolean isPublished = false;
    @Builder.Default
    private String color = "#3B82F6";
    @Builder.Default
    private Priority priority = Priority.MEDIUM;
    
    private String notes;
}
