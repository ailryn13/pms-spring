package com.campusconnect.repository;

import com.campusconnect.model.Announcement;
import com.campusconnect.model.Announcement.AnnouncementType;
import com.campusconnect.model.Announcement.Priority;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    
    // Find by college
    Page<Announcement> findByCollegeId(String collegeId, Pageable pageable);
    
    List<Announcement> findByCollegeIdOrderByIsPinnedDescCreatedAtDesc(String collegeId);
    
    // Find published announcements
    @Query("SELECT a FROM Announcement a WHERE a.collegeId = :collegeId AND a.isPublished = true " +
           "AND (a.expiryDate IS NULL OR a.expiryDate >= :now) " +
           "ORDER BY a.isPinned DESC, a.createdAt DESC")
    List<Announcement> findActiveAnnouncements(@Param("collegeId") String collegeId, 
                                                @Param("now") LocalDateTime now);
    
    // Find by type
    List<Announcement> findByCollegeIdAndTypeOrderByCreatedAtDesc(String collegeId, AnnouncementType type);
    
    // Find by priority
    List<Announcement> findByCollegeIdAndPriorityOrderByCreatedAtDesc(String collegeId, Priority priority);
    
    // Find pinned announcements
    List<Announcement> findByCollegeIdAndIsPinnedTrueOrderByCreatedAtDesc(String collegeId);
    
    // Find unpublished announcements
    List<Announcement> findByCollegeIdAndIsPublishedFalseOrderByCreatedAtDesc(String collegeId);
    
    // Find expired announcements
    @Query("SELECT a FROM Announcement a WHERE a.collegeId = :collegeId AND a.expiryDate < :now")
    List<Announcement> findExpiredAnnouncements(@Param("collegeId") String collegeId, 
                                                 @Param("now") LocalDateTime now);
    
    // Find announcements requiring email notification
    @Query("SELECT a FROM Announcement a WHERE a.sendEmailNotification = true " +
           "AND a.emailSent = false AND a.isPublished = true")
    List<Announcement> findPendingEmailNotifications();
    
    // Update view count
    @Modifying
    @Query("UPDATE Announcement a SET a.views = a.views + 1 WHERE a.id = :id")
    void incrementViewCount(@Param("id") Long id);
    
    // Count by college
    long countByCollegeId(String collegeId);
    
    // Count published by college
    long countByCollegeIdAndIsPublishedTrue(String collegeId);
    
    // Search announcements
    @Query("SELECT a FROM Announcement a WHERE a.collegeId = :collegeId " +
           "AND (LOWER(a.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(a.content) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Announcement> searchAnnouncements(@Param("collegeId") String collegeId, 
                                           @Param("search") String search);
}
