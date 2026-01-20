package com.campusconnect.repository;

import com.campusconnect.model.AnnouncementView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AnnouncementViewRepository extends JpaRepository<AnnouncementView, Long> {
    
    Optional<AnnouncementView> findByAnnouncementIdAndUserId(Long announcementId, Long userId);
    
    boolean existsByAnnouncementIdAndUserId(Long announcementId, Long userId);
    
    List<AnnouncementView> findByAnnouncementId(Long announcementId);
    
    List<AnnouncementView> findByUserId(Long userId);
    
    long countByAnnouncementId(Long announcementId);
    
    void deleteByAnnouncementId(Long announcementId);
}
