package com.campusconnect.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Create Job Drive Request DTO.
 */
@Data
public class CreateJobDriveRequest {
    
    @NotBlank(message = "Company name is required")
    @Size(max = 200, message = "Company name must not exceed 200 characters")
    private String companyName;
    
    private String companyLogoUrl;
    
    private String companyWebsite;
    
    @NotBlank(message = "Job title is required")
    @Size(max = 200, message = "Job title must not exceed 200 characters")
    private String jobTitle;
    
    @NotBlank(message = "Job description is required")
    private String jobDescription;
    
    @NotBlank(message = "Job type is required")
    @Pattern(regexp = "^(FULL_TIME|INTERNSHIP|CONTRACT)$", message = "Invalid job type")
    private String jobType;
    
    private String location;
    
    @DecimalMin(value = "0.0", message = "Salary must be positive")
    private BigDecimal salary;
    
    private String currency = "INR";
    
    @DecimalMin(value = "0.0", message = "10th criteria must be positive")
    @DecimalMax(value = "100.0", message = "10th criteria cannot exceed 100")
    private BigDecimal criteria10th;
    
    @DecimalMin(value = "0.0", message = "12th criteria must be positive")
    @DecimalMax(value = "100.0", message = "12th criteria cannot exceed 100")
    private BigDecimal criteria12th;
    
    @DecimalMin(value = "0.0", message = "CGPA criteria must be positive")
    @DecimalMax(value = "10.0", message = "CGPA criteria cannot exceed 10")
    private BigDecimal criteriaCgpa;
    
    @Min(value = 0, message = "Max active backlogs cannot be negative")
    private Integer maxActiveBacklogs;
    
    @NotEmpty(message = "At least one eligible branch is required")
    private List<String> eligibleBranches;
    
    @NotNull(message = "Registration deadline is required")
    @Future(message = "Registration deadline must be in the future")
    private LocalDateTime registrationDeadline;
    
    @FutureOrPresent(message = "Drive date must be present or in the future")
    private LocalDate driveDate;
    
    private String driveLink;
}
