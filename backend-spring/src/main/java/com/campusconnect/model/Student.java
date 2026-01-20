package com.campusconnect.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Student Entity as per PRD specification.
 * 
 * Fields match exactly with PRD Section 5: Data Schema
 */
@Entity
@Table(name = "students", indexes = {
    @Index(name = "idx_student_college_id", columnList = "college_id"),
    @Index(name = "idx_student_email", columnList = "email"),
    @Index(name = "idx_student_verified", columnList = "is_verified")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Full name is required")
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Column(nullable = false, unique = true, length = 100)
    private String email;
    
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    
    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must be 10 digits")
    @Column(name = "mobile_number", nullable = false, length = 10)
    private String mobileNumber;
    
    @NotNull(message = "10th percentage is required")
    @DecimalMin(value = "0.0", message = "Percentage must be at least 0")
    @DecimalMax(value = "100.0", message = "Percentage cannot exceed 100")
    @Column(name = "tenth_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal tenthPercentage;
    
    @NotNull(message = "12th percentage is required")
    @DecimalMin(value = "0.0", message = "Percentage must be at least 0")
    @DecimalMax(value = "100.0", message = "Percentage cannot exceed 100")
    @Column(name = "twelfth_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal twelfthPercentage;
    
    @NotNull(message = "Current CGPA is required")
    @DecimalMin(value = "0.0", message = "CGPA must be at least 0")
    @DecimalMax(value = "10.0", message = "CGPA cannot exceed 10")
    @Column(name = "current_cgpa", nullable = false, precision = 4, scale = 2)
    private BigDecimal currentCgpa;
    
    @Min(value = 0, message = "Active backlogs cannot be negative")
    @Column(name = "active_backlogs", nullable = false)
    @Builder.Default
    private Integer activeBacklogs = 0;
    
    @Min(value = 0, message = "History backlogs cannot be negative")
    @Column(name = "history_backlogs", nullable = false)
    @Builder.Default
    private Integer historyBacklogs = 0;
    
    @Column(length = 50)
    private String branch;
    
    @Column(name = "resume_url", length = 500)
    private String resumeUrl;
    
    @Column(name = "profile_photo_url", length = 500)
    private String profilePhotoUrl;
    
    /**
     * Verification status - CRITICAL for Moderator Workflow
     * Students cannot apply to drives until is_verified = true
     */
    @Column(name = "is_verified", nullable = false)
    @Builder.Default
    private Boolean isVerified = false;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", length = 30)
    @Builder.Default
    private VerificationStatus verificationStatus = VerificationStatus.PENDING_VERIFICATION;
    
    @Column(name = "verification_notes", length = 500)
    private String verificationNotes;
    
    @Column(name = "verified_by")
    private Long verifiedBy;
    
    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;
    
    @Column(name = "is_placed", nullable = false)
    @Builder.Default
    private Boolean isPlaced = false;
    
    /**
     * Placement status for tracking
     */
    @Column(name = "placement_status", length = 20)
    private String placementStatus;
    
    /**
     * Placement type (NORMAL, DREAM, SUPER_DREAM)
     */
    @Column(name = "placement_type", length = 20)
    private String placementType;
    
    /**
     * Company where student is placed
     */
    @Column(name = "placed_company")
    private String placedCompany;
    
    /**
     * Offer CTC in LPA
     */
    @Column(name = "offer_ctc", precision = 10, scale = 2)
    private BigDecimal offerCtc;
    
    /**
     * Phone number (alternate field name)
     */
    @Column(length = 15)
    private String phone;
    
    /**
     * Current year of study
     */
    @Column(name = "current_year")
    private Integer currentYear;
    
    /**
     * Gender
     */
    @Column(length = 10)
    private String gender;
    
    /**
     * CGPA alias for easier access
     */
    public BigDecimal getCgpa() {
        return currentCgpa;
    }
    
    /**
     * Percentage alias for easier access
     */
    public BigDecimal getPercentage() {
        return twelfthPercentage;
    }
    
    /**
     * Tenant Key - CRITICAL for multi-tenancy
     */
    @NotBlank(message = "College ID is required")
    @Column(name = "college_id", nullable = false, length = 50)
    private String collegeId;
    
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum VerificationStatus {
        PENDING_VERIFICATION,
        VERIFIED,
        REJECTED,
        RESUBMISSION_REQUIRED
    }
}
