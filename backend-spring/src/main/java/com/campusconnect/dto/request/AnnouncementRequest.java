package com.campusconnect.dto.request;

import com.campusconnect.model.Announcement.AnnouncementType;
import com.campusconnect.model.Announcement.Priority;
import com.campusconnect.model.Announcement.TargetAudience;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnnouncementRequest {
    
    @NotBlank(message = "Title is required")
    private String title;
    
    @NotBlank(message = "Content is required")
    private String content;
    
    @Builder.Default
    private AnnouncementType type = AnnouncementType.GENERAL;
    
    @Builder.Default
    private Priority priority = Priority.MEDIUM;
    
    @Builder.Default
    private TargetAudience targetAudience = TargetAudience.ALL;
    
    private List<String> targetBranches;
    
    private List<Integer> targetYears;
    
    @Builder.Default
    private Boolean isPublished = false;
    
    private LocalDateTime publishDate;
    
    private LocalDateTime expiryDate;
    
    @Builder.Default
    private Boolean isPinned = false;
    
    private Long relatedJobId;
    
    private Long relatedDriveId;
    
    @Builder.Default
    private Boolean sendEmailNotification = false;
}
