package com.campusconnect.dto.response;

import com.campusconnect.model.Company;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyResponse {
    
    private Long id;
    private String collegeId;
    private String name;
    private String displayName;
    private String logoUrl;
    private String website;
    private Company.Industry industry;
    private Company.CompanySize companySize;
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
    private Company.CompanyTier tier;
    
    // Preferences
    private List<String> preferredBranches;
    private List<String> preferredSkills;
    private BigDecimal minimumCgpa;
    private Boolean allowBacklogs;
    private Integer maxBacklogs;
    
    // Social Links
    private String linkedinUrl;
    private String twitterUrl;
    
    // Statistics
    private Integer totalJobsPosted;
    private Integer totalStudentsHired;
    private Integer activeJobs;
    private LocalDateTime lastVisitDate;
    
    // Rating
    private BigDecimal ratingOverall;
    private Integer reviewCount;
    
    // Status
    private Company.CompanyStatus status;
    private String blacklistReason;
    
    private String notes;
    private Long createdById;
    private Long lastModifiedById;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static CompanyResponse fromEntity(Company company) {
        return CompanyResponse.builder()
                .id(company.getId())
                .collegeId(company.getCollegeId())
                .name(company.getName())
                .displayName(company.getDisplayName())
                .logoUrl(company.getLogoUrl())
                .website(company.getWebsite())
                .industry(company.getIndustry())
                .companySize(company.getCompanySize())
                .description(company.getDescription())
                .hqCity(company.getHqCity())
                .hqState(company.getHqState())
                .hqCountry(company.getHqCountry())
                .contactPersonName(company.getContactPersonName())
                .contactPersonDesignation(company.getContactPersonDesignation())
                .contactPersonEmail(company.getContactPersonEmail())
                .contactPersonPhone(company.getContactPersonPhone())
                .addressStreet(company.getAddressStreet())
                .addressCity(company.getAddressCity())
                .addressState(company.getAddressState())
                .addressPincode(company.getAddressPincode())
                .addressCountry(company.getAddressCountry())
                .tier(company.getTier())
                .preferredBranches(company.getPreferredBranches())
                .preferredSkills(company.getPreferredSkills())
                .minimumCgpa(company.getMinimumCgpa())
                .allowBacklogs(company.getAllowBacklogs())
                .maxBacklogs(company.getMaxBacklogs())
                .linkedinUrl(company.getLinkedinUrl())
                .twitterUrl(company.getTwitterUrl())
                .totalJobsPosted(company.getTotalJobsPosted())
                .totalStudentsHired(company.getTotalStudentsHired())
                .activeJobs(company.getActiveJobs())
                .lastVisitDate(company.getLastVisitDate())
                .ratingOverall(company.getRatingOverall())
                .reviewCount(company.getReviewCount())
                .status(company.getStatus())
                .blacklistReason(company.getBlacklistReason())
                .notes(company.getNotes())
                .createdById(company.getCreatedById())
                .lastModifiedById(company.getLastModifiedById())
                .createdAt(company.getCreatedAt())
                .updatedAt(company.getUpdatedAt())
                .build();
    }
}
