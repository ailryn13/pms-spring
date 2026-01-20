package com.campusconnect.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Student Update Request DTO.
 */
@Data
public class StudentUpdateRequest {
    
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String fullName;
    
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid Indian mobile number")
    private String mobileNumber;
    
    @DecimalMin(value = "0.0", message = "10th percentage must be positive")
    @DecimalMax(value = "100.0", message = "10th percentage cannot exceed 100")
    private BigDecimal tenthPercentage;
    
    @DecimalMin(value = "0.0", message = "12th percentage must be positive")
    @DecimalMax(value = "100.0", message = "12th percentage cannot exceed 100")
    private BigDecimal twelfthPercentage;
    
    @DecimalMin(value = "0.0", message = "CGPA must be positive")
    @DecimalMax(value = "10.0", message = "CGPA cannot exceed 10")
    private BigDecimal currentCgpa;
    
    @Min(value = 0, message = "Active backlogs cannot be negative")
    private Integer activeBacklogs;
    
    @Min(value = 0, message = "History backlogs cannot be negative")
    private Integer historyBacklogs;
    
    private String branch;
}
