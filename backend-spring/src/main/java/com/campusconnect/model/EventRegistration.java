package com.campusconnect.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Event Registration Entity
 * 
 * Tracks student registrations for events
 */
@Entity
@Table(name = "event_registrations", indexes = {
    @Index(name = "idx_event_reg_event", columnList = "event_id"),
    @Index(name = "idx_event_reg_student", columnList = "student_id"),
    @Index(name = "idx_event_reg_status", columnList = "status")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_event_student", columnNames = {"event_id", "student_id"})
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventRegistration {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "event_id", nullable = false)
    private Long eventId;
    
    @Column(name = "student_id", nullable = false)
    private Long studentId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private RegistrationStatus status = RegistrationStatus.REGISTERED;
    
    @Column(name = "attended_at")
    private LocalDateTime attendedAt;
    
    @Column(columnDefinition = "TEXT")
    private String feedback;
    
    @CreatedDate
    @Column(name = "registered_at", updatable = false)
    private LocalDateTime registeredAt;
    
    public enum RegistrationStatus {
        REGISTERED, CONFIRMED, ATTENDED, ABSENT, CANCELLED
    }
}
