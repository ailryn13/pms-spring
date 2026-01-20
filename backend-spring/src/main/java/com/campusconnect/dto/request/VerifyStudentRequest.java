package com.campusconnect.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Verify Student Request DTO.
 */
@Data
public class VerifyStudentRequest {
    
    @NotNull(message = "Approval status is required")
    private Boolean approved;
    
    private String notes;
}
