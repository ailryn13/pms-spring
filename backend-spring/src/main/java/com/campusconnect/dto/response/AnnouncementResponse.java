package com.campusconnect.dto.response;

import com.campusconnect.model.Announcement;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnnouncementResponse {
    
    private Long id;
    private String title;
    private String content;
    private String collegeId;
    private Long createdById;
    private String createdByName;
    private Announcement.AnnouncementType type;
    private Announcement.Priority priority;
    private Announcement.TargetAudience targetAudience;
    private List<String> targetBranches;
    private List<Integer> targetYears;
    private Boolean isPublished;
    private LocalDateTime publishDate;
    private LocalDateTime expiryDate;
    private Boolean isPinned;
    private Long relatedJobId;
    private Long relatedDriveId;
    private Integer views;
    private Boolean sendEmailNotification;
    private Boolean emailSent;
    private LocalDateTime emailSentAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Additional fields
    private Boolean hasViewed;
    private Boolean isActive;
    
    public static AnnouncementResponse fromEntity(Announcement announcement) {
        return AnnouncementResponse.builder()
                .id(announcement.getId())
                .title(announcement.getTitle())
                .content(announcement.getContent())
                .collegeId(announcement.getCollegeId())
                .createdById(announcement.getCreatedById())
                .createdByName(announcement.getCreatedByName())
                .type(announcement.getType())
                .priority(announcement.getPriority())
                .targetAudience(announcement.getTargetAudience())
                .targetBranches(announcement.getTargetBranches())
                .targetYears(announcement.getTargetYears())
                .isPublished(announcement.getIsPublished())
                .publishDate(announcement.getPublishDate())
                .expiryDate(announcement.getExpiryDate())
                .isPinned(announcement.getIsPinned())
                .relatedJobId(announcement.getRelatedJobId())
                .relatedDriveId(announcement.getRelatedDriveId())
                .views(announcement.getViews())
                .sendEmailNotification(announcement.getSendEmailNotification())
                .emailSent(announcement.getEmailSent())
                .emailSentAt(announcement.getEmailSentAt())
                .createdAt(announcement.getCreatedAt())
                .updatedAt(announcement.getUpdatedAt())
                .isActive(announcement.isActive())
                .build();
    }
}
