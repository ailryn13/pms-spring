package com.campusconnect.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * College Entity - Represents a tenant in the multi-tenant system.
 * 
 * Each college is an isolated tenant with its own data.
 */
@Entity
@Table(name = "colleges", indexes = {
    @Index(name = "idx_college_code", columnList = "code")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class College {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * Unique college code - Used as tenant identifier (college_id)
     */
    @NotBlank(message = "College code is required")
    @Column(nullable = false, unique = true, length = 50)
    private String code;
    
    @NotBlank(message = "College name is required")
    @Column(nullable = false, length = 200)
    private String name;
    
    @Column(length = 500)
    private String address;
    
    @Column(length = 100)
    private String city;
    
    @Column(length = 100)
    private String state;
    
    @Column(length = 10)
    private String pincode;
    
    @Email
    @Column(name = "contact_email", length = 100)
    private String contactEmail;
    
    @Column(name = "contact_phone", length = 15)
    private String contactPhone;
    
    @Column(length = 200)
    private String website;
    
    @Column(name = "logo_url", length = 500)
    private String logoUrl;
    
    /**
     * Subscription status for SaaS model
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "subscription_status", nullable = false, length = 20)
    @Builder.Default
    private SubscriptionStatus subscriptionStatus = SubscriptionStatus.TRIAL;
    
    @Column(name = "subscription_expires_at")
    private LocalDateTime subscriptionExpiresAt;
    
    @Column(name = "max_students")
    @Builder.Default
    private Integer maxStudents = 1000;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;
    
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    public enum SubscriptionStatus {
        TRIAL,
        ACTIVE,
        EXPIRED,
        SUSPENDED
    }
}
