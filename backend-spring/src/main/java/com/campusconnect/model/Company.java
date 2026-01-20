package com.campusconnect.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Company Entity
 * 
 * Companies that participate in placement drives
 */
@Entity
@Table(name = "companies", indexes = {
    @Index(name = "idx_company_college", columnList = "college_id"),
    @Index(name = "idx_company_name", columnList = "name"),
    @Index(name = "idx_company_status", columnList = "status")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Company {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "college_id", nullable = false, length = 50)
    private String collegeId;
    
    @NotBlank(message = "Company name is required")
    @Column(nullable = false)
    private String name;
    
    @Column(name = "display_name")
    private String displayName;
    
    @Column(name = "logo_url", length = 500)
    private String logoUrl;
    
    private String website;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private Industry industry;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "company_size", length = 20)
    private CompanySize companySize;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    // Headquarters
    @Column(name = "hq_city", length = 100)
    private String hqCity;
    
    @Column(name = "hq_state", length = 100)
    private String hqState;
    
    @Column(name = "hq_country", length = 100)
    private String hqCountry;
    
    // Contact Person
    @Column(name = "contact_person_name", length = 100)
    private String contactPersonName;
    
    @Column(name = "contact_person_designation", length = 100)
    private String contactPersonDesignation;
    
    @Column(name = "contact_person_email", length = 100)
    private String contactPersonEmail;
    
    @Column(name = "contact_person_phone", length = 20)
    private String contactPersonPhone;
    
    // Address
    @Column(name = "address_street")
    private String addressStreet;
    
    @Column(name = "address_city", length = 100)
    private String addressCity;
    
    @Column(name = "address_state", length = 100)
    private String addressState;
    
    @Column(name = "address_pincode", length = 10)
    private String addressPincode;
    
    @Column(name = "address_country", length = 100)
    private String addressCountry;
    
    // Company Tier Classification
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private CompanyTier tier = CompanyTier.NORMAL;
    
    @ElementCollection
    @CollectionTable(name = "company_preferred_branches", joinColumns = @JoinColumn(name = "company_id"))
    @Column(name = "branch")
    @Builder.Default
    private List<String> preferredBranches = new ArrayList<>();
    
    @ElementCollection
    @CollectionTable(name = "company_preferred_skills", joinColumns = @JoinColumn(name = "company_id"))
    @Column(name = "skill")
    @Builder.Default
    private List<String> preferredSkills = new ArrayList<>();
    
    @Column(name = "minimum_cgpa", precision = 3, scale = 2)
    private BigDecimal minimumCgpa;
    
    @Column(name = "allow_backlogs")
    @Builder.Default
    private Boolean allowBacklogs = true;
    
    @Column(name = "max_backlogs")
    @Builder.Default
    private Integer maxBacklogs = 0;
    
    // Social Links
    @Column(name = "linkedin_url")
    private String linkedinUrl;
    
    @Column(name = "twitter_url")
    private String twitterUrl;
    
    // Statistics
    @Column(name = "total_jobs_posted")
    @Builder.Default
    private Integer totalJobsPosted = 0;
    
    @Column(name = "total_students_hired")
    @Builder.Default
    private Integer totalStudentsHired = 0;
    
    @Column(name = "active_jobs")
    @Builder.Default
    private Integer activeJobs = 0;
    
    @Column(name = "last_visit_date")
    private LocalDateTime lastVisitDate;
    
    // Rating
    @Column(name = "rating_overall", precision = 2, scale = 1)
    @Builder.Default
    private BigDecimal ratingOverall = BigDecimal.ZERO;
    
    @Column(name = "review_count")
    @Builder.Default
    private Integer reviewCount = 0;
    
    // Status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private CompanyStatus status = CompanyStatus.ACTIVE;
    
    @Column(name = "blacklist_reason")
    private String blacklistReason;
    
    // Notes (admin only)
    @Column(columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "created_by_id")
    private Long createdById;
    
    @Column(name = "last_modified_by_id")
    private Long lastModifiedById;
    
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum Industry {
        IT_SOFTWARE, CONSULTING, FINANCE_BANKING, MANUFACTURING, 
        E_COMMERCE, HEALTHCARE, EDUCATION, AUTOMOTIVE, 
        TELECOMMUNICATIONS, RETAIL, OTHER
    }
    
    public enum CompanySize {
        SIZE_1_50, SIZE_51_200, SIZE_201_500, SIZE_501_1000, SIZE_1000_PLUS
    }
    
    public enum CompanyTier {
        SUPER_DREAM, DREAM, NORMAL
    }
    
    public enum CompanyStatus {
        ACTIVE, INACTIVE, BLACKLISTED
    }
}
