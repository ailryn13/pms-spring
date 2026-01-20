package com.campusconnect.dto.response;

import com.campusconnect.model.Event;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventResponse {
    
    private Long id;
    private String collegeId;
    private String title;
    private String description;
    private Event.EventType eventType;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Boolean isAllDay;
    
    // Location
    private Event.LocationType locationType;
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
    private Event.EventTargetAudience targetAudience;
    private List<String> targetBranches;
    private List<Integer> targetYears;
    private BigDecimal minCgpa;
    private Integer maxBacklogs;
    
    // Capacity and registration
    private Integer capacity;
    private Boolean registrationRequired;
    private LocalDateTime registrationDeadline;
    private Integer registeredCount;
    
    // Status and visibility
    private Event.EventStatus status;
    private Boolean isPublished;
    private String color;
    private Event.Priority priority;
    
    private String notes;
    private Long createdById;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Additional fields
    private Boolean isRegistered;
    private Boolean canRegister;
    
    public static EventResponse fromEntity(Event event) {
        return EventResponse.builder()
                .id(event.getId())
                .collegeId(event.getCollegeId())
                .title(event.getTitle())
                .description(event.getDescription())
                .eventType(event.getEventType())
                .startDate(event.getStartDate())
                .endDate(event.getEndDate())
                .isAllDay(event.getIsAllDay())
                .locationType(event.getLocationType())
                .venue(event.getVenue())
                .room(event.getRoom())
                .building(event.getBuilding())
                .onlineLink(event.getOnlineLink())
                .platform(event.getPlatform())
                .relatedJobId(event.getRelatedJobId())
                .relatedDriveId(event.getRelatedDriveId())
                .companyName(event.getCompanyName())
                .companyLogoUrl(event.getCompanyLogoUrl())
                .targetAudience(event.getTargetAudience())
                .targetBranches(event.getTargetBranches())
                .targetYears(event.getTargetYears())
                .minCgpa(event.getMinCgpa())
                .maxBacklogs(event.getMaxBacklogs())
                .capacity(event.getCapacity())
                .registrationRequired(event.getRegistrationRequired())
                .registrationDeadline(event.getRegistrationDeadline())
                .registeredCount(event.getRegisteredCount())
                .status(event.getStatus())
                .isPublished(event.getIsPublished())
                .color(event.getColor())
                .priority(event.getPriority())
                .notes(event.getNotes())
                .createdById(event.getCreatedById())
                .createdByName(event.getCreatedByName())
                .createdAt(event.getCreatedAt())
                .updatedAt(event.getUpdatedAt())
                .build();
    }
}
