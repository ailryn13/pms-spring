package com.campusconnect.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Invitation Entity
 * 
 * Student registration invitations sent by admins/moderators
 */
@Entity
@Table(name = "invitations", indexes = {
    @Index(name = "idx_invitation_email", columnList = "email"),
    @Index(name = "idx_invitation_token", columnList = "token"),
    @Index(name = "idx_invitation_college", columnList = "college_id"),
    @Index(name = "idx_invitation_status", columnList = "status")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Invitation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Column(nullable = false)
    private String email;
    
    @NotBlank(message = "Full name is required")
    @Column(name = "full_name", nullable = false)
    private String fullName;
    
    @Column(name = "roll_number", length = 50)
    private String rollNumber;
    
    @NotBlank(message = "Department is required")
    @Column(nullable = false, length = 50)
    private String department;
    
    @Column(name = "college_id", nullable = false, length = 50)
    private String collegeId;
    
    @Column(nullable = false, unique = true, length = 100)
    private String token;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private InvitationStatus status = InvitationStatus.PENDING;
    
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
    
    @Column(name = "used_at")
    private LocalDateTime usedAt;
    
    @Column(name = "used_by_id")
    private Long usedById;
    
    @Column(name = "email_sent")
    @Builder.Default
    private Boolean emailSent = false;
    
    @Column(name = "email_sent_at")
    private LocalDateTime emailSentAt;
    
    @Column(name = "resend_count")
    @Builder.Default
    private Integer resendCount = 0;
    
    @Column(name = "created_by_id", nullable = false)
    private Long createdById;
    
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * Generate unique invitation token
     */
    public void generateToken() {
        this.token = UUID.randomUUID().toString().replace("-", "") + 
                     UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
    
    /**
     * Get registration link
     */
    public String getRegistrationLink(String baseUrl) {
        return baseUrl + "/register?token=" + this.token;
    }
    
    /**
     * Check if invitation is valid
     */
    public boolean isValid() {
        return status == InvitationStatus.PENDING && 
               LocalDateTime.now().isBefore(expiresAt);
    }
    
    /**
     * Mark invitation as used
     */
    public void markAsUsed(Long userId) {
        this.status = InvitationStatus.USED;
        this.usedAt = LocalDateTime.now();
        this.usedById = userId;
    }
    
    public enum InvitationStatus {
        PENDING, USED, EXPIRED, CANCELLED
    }
}
