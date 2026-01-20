package com.campusconnect.dto.request;

import lombok.Data;

/**
 * Proctoring Warning Request DTO.
 * 
 * Sent by frontend when user triggers a proctoring rule violation.
 */
@Data
public class ProctoringWarningRequest {
    
    private WarningType warningType;
    
    private String details;
    
    public enum WarningType {
        TAB_SWITCH,
        COPY_PASTE,
        RIGHT_CLICK,
        FULLSCREEN_EXIT
    }
}
