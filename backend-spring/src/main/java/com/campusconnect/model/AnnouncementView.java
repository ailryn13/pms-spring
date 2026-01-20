package com.campusconnect.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Announcement View Entity
 * 
 * Tracks which users have viewed which announcements
 */
@Entity
@Table(name = "announcement_views", indexes = {
    @Index(name = "idx_announcement_view_announcement", columnList = "announcement_id"),
    @Index(name = "idx_announcement_view_user", columnList = "user_id")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_announcement_user", columnNames = {"announcement_id", "user_id"})
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnnouncementView {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "announcement_id", nullable = false)
    private Long announcementId;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @CreatedDate
    @Column(name = "viewed_at", updatable = false)
    private LocalDateTime viewedAt;
}
