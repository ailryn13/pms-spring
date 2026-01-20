package com.campusconnect.service;

import com.campusconnect.dto.request.AnnouncementRequest;
import com.campusconnect.dto.response.AnnouncementResponse;
import com.campusconnect.dto.response.PagedResponse;
import com.campusconnect.exception.ResourceNotFoundException;
import com.campusconnect.model.Announcement;
import com.campusconnect.model.AnnouncementView;
import com.campusconnect.model.User;
import com.campusconnect.repository.AnnouncementRepository;
import com.campusconnect.repository.AnnouncementViewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AnnouncementService {
    
    private final AnnouncementRepository announcementRepository;
    private final AnnouncementViewRepository announcementViewRepository;
    
    /**
     * Create a new announcement
     */
    public AnnouncementResponse createAnnouncement(AnnouncementRequest request, User user) {
        Announcement announcement = Announcement.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .collegeId(user.getCollegeId())
                .createdById(user.getId())
                .createdByName(user.getFullName())
                .type(request.getType())
                .priority(request.getPriority())
                .targetAudience(request.getTargetAudience())
                .targetBranches(request.getTargetBranches())
                .targetYears(request.getTargetYears())
                .isPublished(request.getIsPublished())
                .publishDate(request.getPublishDate())
                .expiryDate(request.getExpiryDate())
                .isPinned(request.getIsPinned())
                .relatedJobId(request.getRelatedJobId())
                .relatedDriveId(request.getRelatedDriveId())
                .sendEmailNotification(request.getSendEmailNotification())
                .build();
        
        announcement = announcementRepository.save(announcement);
        log.info("Created announcement: {} by user: {}", announcement.getId(), user.getEmail());
        
        return AnnouncementResponse.fromEntity(announcement);
    }
    
    /**
     * Get all announcements for a college
     */
    @Transactional(readOnly = true)
    public List<AnnouncementResponse> getAllAnnouncements(String collegeId, Long userId) {
        List<Announcement> announcements = announcementRepository
                .findByCollegeIdOrderByIsPinnedDescCreatedAtDesc(collegeId);
        
        return announcements.stream()
                .map(ann -> {
                    AnnouncementResponse response = AnnouncementResponse.fromEntity(ann);
                    response.setHasViewed(hasUserViewed(ann.getId(), userId));
                    return response;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Get active/published announcements
     */
    @Transactional(readOnly = true)
    public List<AnnouncementResponse> getActiveAnnouncements(String collegeId, Long userId) {
        List<Announcement> announcements = announcementRepository
                .findActiveAnnouncements(collegeId, LocalDateTime.now());
        
        return announcements.stream()
                .map(ann -> {
                    AnnouncementResponse response = AnnouncementResponse.fromEntity(ann);
                    response.setHasViewed(hasUserViewed(ann.getId(), userId));
                    return response;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Get announcement by ID
     */
    @Transactional(readOnly = true)
    public AnnouncementResponse getAnnouncementById(Long id, String collegeId, Long userId) {
        Announcement announcement = announcementRepository.findById(id)
                .filter(a -> a.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found"));
        
        AnnouncementResponse response = AnnouncementResponse.fromEntity(announcement);
        response.setHasViewed(hasUserViewed(id, userId));
        return response;
    }
    
    /**
     * Update announcement
     */
    public AnnouncementResponse updateAnnouncement(Long id, AnnouncementRequest request, User user) {
        Announcement announcement = announcementRepository.findById(id)
                .filter(a -> a.getCollegeId().equals(user.getCollegeId()))
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found"));
        
        announcement.setTitle(request.getTitle());
        announcement.setContent(request.getContent());
        announcement.setType(request.getType());
        announcement.setPriority(request.getPriority());
        announcement.setTargetAudience(request.getTargetAudience());
        announcement.setTargetBranches(request.getTargetBranches());
        announcement.setTargetYears(request.getTargetYears());
        announcement.setIsPublished(request.getIsPublished());
        announcement.setPublishDate(request.getPublishDate());
        announcement.setExpiryDate(request.getExpiryDate());
        announcement.setIsPinned(request.getIsPinned());
        announcement.setRelatedJobId(request.getRelatedJobId());
        announcement.setRelatedDriveId(request.getRelatedDriveId());
        announcement.setSendEmailNotification(request.getSendEmailNotification());
        
        announcement = announcementRepository.save(announcement);
        log.info("Updated announcement: {} by user: {}", id, user.getEmail());
        
        return AnnouncementResponse.fromEntity(announcement);
    }
    
    /**
     * Delete announcement
     */
    public void deleteAnnouncement(Long id, String collegeId) {
        Announcement announcement = announcementRepository.findById(id)
                .filter(a -> a.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found"));
        
        announcementViewRepository.deleteByAnnouncementId(id);
        announcementRepository.delete(announcement);
        log.info("Deleted announcement: {}", id);
    }
    
    /**
     * Mark announcement as viewed
     */
    public void markAsViewed(Long announcementId, Long userId) {
        if (!announcementViewRepository.existsByAnnouncementIdAndUserId(announcementId, userId)) {
            AnnouncementView view = AnnouncementView.builder()
                    .announcementId(announcementId)
                    .userId(userId)
                    .build();
            announcementViewRepository.save(view);
            announcementRepository.incrementViewCount(announcementId);
        }
    }
    
    /**
     * Check if user has viewed announcement
     */
    @Transactional(readOnly = true)
    public boolean hasUserViewed(Long announcementId, Long userId) {
        return announcementViewRepository.existsByAnnouncementIdAndUserId(announcementId, userId);
    }
    
    /**
     * Search announcements
     */
    @Transactional(readOnly = true)
    public List<AnnouncementResponse> searchAnnouncements(String collegeId, String search) {
        return announcementRepository.searchAnnouncements(collegeId, search).stream()
                .map(AnnouncementResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Publish announcement
     */
    public AnnouncementResponse publishAnnouncement(Long id, String collegeId) {
        Announcement announcement = announcementRepository.findById(id)
                .filter(a -> a.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found"));
        
        announcement.setIsPublished(true);
        announcement.setPublishDate(LocalDateTime.now());
        announcement = announcementRepository.save(announcement);
        
        return AnnouncementResponse.fromEntity(announcement);
    }
    
    /**
     * Unpublish announcement
     */
    public AnnouncementResponse unpublishAnnouncement(Long id, String collegeId) {
        Announcement announcement = announcementRepository.findById(id)
                .filter(a -> a.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found"));
        
        announcement.setIsPublished(false);
        announcement = announcementRepository.save(announcement);
        
        return AnnouncementResponse.fromEntity(announcement);
    }
    
    /**
     * Pin/Unpin announcement
     */
    public AnnouncementResponse togglePin(Long id, String collegeId) {
        Announcement announcement = announcementRepository.findById(id)
                .filter(a -> a.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found"));
        
        announcement.setIsPinned(!announcement.getIsPinned());
        announcement = announcementRepository.save(announcement);
        
        return AnnouncementResponse.fromEntity(announcement);
    }
}
