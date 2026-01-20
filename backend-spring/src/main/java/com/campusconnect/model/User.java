package com.campusconnect.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * User Entity for authentication and authorization.
 * 
 * Supports RBAC with roles: STUDENT, MODERATOR, ADMIN, SUPER_ADMIN
 */
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_user_email", columnList = "email"),
        @Index(name = "idx_user_college_id", columnList = "college_id"),
        @Index(name = "idx_user_role", columnList = "role")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @NotBlank(message = "Full name is required")
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    /**
     * For MODERATOR role - the department they manage
     */
    @Column(name = "assigned_department", length = 50)
    private String assignedDepartment;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "is_locked", nullable = false)
    @Builder.Default
    private Boolean isLocked = false;

    @Column(name = "failed_login_attempts", nullable = false)
    @Builder.Default
    private Integer failedLoginAttempts = 0;

    @Column(name = "lock_until")
    private LocalDateTime lockUntil;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    /**
     * Tenant Key - CRITICAL for multi-tenancy
     * NULL for SUPER_ADMIN (global access)
     */
    @Column(name = "college_id", length = 50)
    private String collegeId;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * User roles as per PRD Section 3
     */
    public enum Role {
        /**
         * Student - Creates profile, applies to drives, takes assessments
         * Access: Read/Write Own Data Only
         */
        STUDENT,

        /**
         * Moderator (Department Coordinator) - Verifies student data
         * Access: Read/Write Students in assigned Department
         */
        MODERATOR,

        /**
         * Placement Officer (Admin) - Creates Job Drives, manages tests
         * Access: Full Read/Write for their College
         */
        ADMIN,

        /**
         * Super Admin (SaaS Owner) - Onboards new colleges
         * Access: Global System Config
         */
        SUPER_ADMIN
    }

    /**
     * Check if account is currently locked
     */
    public boolean isCurrentlyLocked() {
        if (!Boolean.TRUE.equals(isLocked))
            return false;
        if (lockUntil == null)
            return true;
        return LocalDateTime.now().isBefore(lockUntil);
    }
}
