package com.campusconnect.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Job Drive Response DTO.
 */
@Data
@Builder
public class JobDriveResponse {
    
    private Long id;
    private String companyName;
    private String companyLogoUrl;
    private String companyWebsite;
    private String jobTitle;
    private String jobDescription;
    private String jobType;
    private String location;
    private BigDecimal salary;
    private String currency;
    private BigDecimal criteria10th;
    private BigDecimal criteria12th;
    private BigDecimal criteriaCgpa;
    private Integer maxActiveBacklogs;
    private List<String> eligibleBranches;
    private LocalDateTime registrationDeadline;
    private LocalDate driveDate;
    private String driveLink;
    private String status;
    private Integer applicationCount;
    private LocalDateTime createdAt;
}
