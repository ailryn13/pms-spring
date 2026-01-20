package com.campusconnect.dto.request;

import com.campusconnect.model.Company.CompanySize;
import com.campusconnect.model.Company.CompanyStatus;
import com.campusconnect.model.Company.CompanyTier;
import com.campusconnect.model.Company.Industry;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyRequest {
    
    @NotBlank(message = "Company name is required")
    private String name;
    
    private String displayName;
    
    private String logoUrl;
    
    private String website;
    
    private Industry industry;
    
    private CompanySize companySize;
    
    private String description;
    
    // Headquarters
    private String hqCity;
    private String hqState;
    private String hqCountry;
    
    // Contact Person
    private String contactPersonName;
    private String contactPersonDesignation;
    private String contactPersonEmail;
    private String contactPersonPhone;
    
    // Address
    private String addressStreet;
    private String addressCity;
    private String addressState;
    private String addressPincode;
    private String addressCountry;
    
    // Classification
    @Builder.Default
    private CompanyTier tier = CompanyTier.NORMAL;
    
    // Preferences
    private List<String> preferredBranches;
    private List<String> preferredSkills;
    private BigDecimal minimumCgpa;
    @Builder.Default
    private Boolean allowBacklogs = true;
    private Integer maxBacklogs;
    
    // Social Links
    private String linkedinUrl;
    private String twitterUrl;
    
    @Builder.Default
    private CompanyStatus status = CompanyStatus.ACTIVE;
    
    private String notes;
}
