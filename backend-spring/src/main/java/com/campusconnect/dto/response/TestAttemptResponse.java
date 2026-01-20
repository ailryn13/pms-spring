package com.campusconnect.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Test Attempt Response DTO.
 */
@Data
@Builder
public class TestAttemptResponse {
    
    private Long id;
    private Long testId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime submittedAt;
    private Integer tabSwitchCount;
    private Integer copyPasteAttempts;
    private Integer rightClickAttempts;
    private Integer fullscreenExits;
    private Boolean isDisqualified;
    private String disqualificationReason;
    private Integer score;
    private String attemptStatus;
    private Boolean canContinue;
}
