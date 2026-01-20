package com.campusconnect.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Student Registration Request DTO.
 */
@Data
public class StudentRegistrationRequest {
    
    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String fullName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Pattern(
        regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=]).*$",
        message = "Password must contain at least one digit, lowercase, uppercase, and special character"
    )
    private String password;
    
    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid Indian mobile number")
    private String mobileNumber;
    
    @NotNull(message = "10th percentage is required")
    @DecimalMin(value = "0.0", message = "10th percentage must be positive")
    @DecimalMax(value = "100.0", message = "10th percentage cannot exceed 100")
    private BigDecimal tenthPercentage;
    
    @NotNull(message = "12th percentage is required")
    @DecimalMin(value = "0.0", message = "12th percentage must be positive")
    @DecimalMax(value = "100.0", message = "12th percentage cannot exceed 100")
    private BigDecimal twelfthPercentage;
    
    @NotNull(message = "Current CGPA is required")
    @DecimalMin(value = "0.0", message = "CGPA must be positive")
    @DecimalMax(value = "10.0", message = "CGPA cannot exceed 10")
    private BigDecimal currentCgpa;
    
    @Min(value = 0, message = "Active backlogs cannot be negative")
    private Integer activeBacklogs = 0;
    
    @Min(value = 0, message = "History backlogs cannot be negative")
    private Integer historyBacklogs = 0;
    
    @NotBlank(message = "Branch is required")
    private String branch;
}
