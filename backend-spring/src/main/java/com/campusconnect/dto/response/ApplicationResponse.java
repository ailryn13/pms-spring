package com.campusconnect.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Application Response DTO.
 */
@Data
@Builder
public class ApplicationResponse {
    
    private Long id;
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private Long jobDriveId;
    private String companyName;
    private String jobTitle;
    private LocalDateTime appliedAt;
    private String status;
    private Integer atsScore;
    private String atsKeywordsMatched;
    private String resumeSnapshotUrl;
}
