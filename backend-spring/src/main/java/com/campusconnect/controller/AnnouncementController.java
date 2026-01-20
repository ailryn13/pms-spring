package com.campusconnect.controller;

import com.campusconnect.dto.request.AnnouncementRequest;
import com.campusconnect.dto.response.AnnouncementResponse;
import com.campusconnect.dto.response.ApiResponse;
import com.campusconnect.model.User;
import com.campusconnect.security.CurrentUser;
import com.campusconnect.service.AnnouncementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/announcements")
@RequiredArgsConstructor
@Tag(name = "Announcements", description = "Announcement management APIs")
public class AnnouncementController {
    
    private final AnnouncementService announcementService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Create announcement")
    public ResponseEntity<ApiResponse<AnnouncementResponse>> createAnnouncement(
            @Valid @RequestBody AnnouncementRequest request,
            @CurrentUser User user) {
        
        AnnouncementResponse announcement = announcementService.createAnnouncement(request, user);
        return ResponseEntity.ok(ApiResponse.success("Announcement created successfully", announcement));
    }
    
    @GetMapping
    @Operation(summary = "Get all announcements")
    public ResponseEntity<ApiResponse<List<AnnouncementResponse>>> getAllAnnouncements(
            @CurrentUser User user) {
        
        List<AnnouncementResponse> announcements = announcementService
                .getAllAnnouncements(user.getCollegeId(), user.getId());
        return ResponseEntity.ok(ApiResponse.success(announcements));
    }
    
    @GetMapping("/active")
    @Operation(summary = "Get active/published announcements")
    public ResponseEntity<ApiResponse<List<AnnouncementResponse>>> getActiveAnnouncements(
            @CurrentUser User user) {
        
        List<AnnouncementResponse> announcements = announcementService
                .getActiveAnnouncements(user.getCollegeId(), user.getId());
        return ResponseEntity.ok(ApiResponse.success(announcements));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get announcement by ID")
    public ResponseEntity<ApiResponse<AnnouncementResponse>> getAnnouncementById(
            @PathVariable Long id,
            @CurrentUser User user) {
        
        AnnouncementResponse announcement = announcementService
                .getAnnouncementById(id, user.getCollegeId(), user.getId());
        return ResponseEntity.ok(ApiResponse.success(announcement));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Update announcement")
    public ResponseEntity<ApiResponse<AnnouncementResponse>> updateAnnouncement(
            @PathVariable Long id,
            @Valid @RequestBody AnnouncementRequest request,
            @CurrentUser User user) {
        
        AnnouncementResponse announcement = announcementService.updateAnnouncement(id, request, user);
        return ResponseEntity.ok(ApiResponse.success("Announcement updated successfully", announcement));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Delete announcement")
    public ResponseEntity<ApiResponse<Void>> deleteAnnouncement(
            @PathVariable Long id,
            @CurrentUser User user) {
        
        announcementService.deleteAnnouncement(id, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success("Announcement deleted successfully", null));
    }
    
    @PostMapping("/{id}/view")
    @Operation(summary = "Mark announcement as viewed")
    public ResponseEntity<ApiResponse<Void>> markAsViewed(
            @PathVariable Long id,
            @CurrentUser User user) {
        
        announcementService.markAsViewed(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Marked as viewed", null));
    }
    
    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Publish announcement")
    public ResponseEntity<ApiResponse<AnnouncementResponse>> publishAnnouncement(
            @PathVariable Long id,
            @CurrentUser User user) {
        
        AnnouncementResponse announcement = announcementService.publishAnnouncement(id, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success("Announcement published", announcement));
    }
    
    @PostMapping("/{id}/unpublish")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Unpublish announcement")
    public ResponseEntity<ApiResponse<AnnouncementResponse>> unpublishAnnouncement(
            @PathVariable Long id,
            @CurrentUser User user) {
        
        AnnouncementResponse announcement = announcementService.unpublishAnnouncement(id, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success("Announcement unpublished", announcement));
    }
    
    @PostMapping("/{id}/toggle-pin")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Toggle pin status")
    public ResponseEntity<ApiResponse<AnnouncementResponse>> togglePin(
            @PathVariable Long id,
            @CurrentUser User user) {
        
        AnnouncementResponse announcement = announcementService.togglePin(id, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success(announcement));
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search announcements")
    public ResponseEntity<ApiResponse<List<AnnouncementResponse>>> searchAnnouncements(
            @RequestParam String q,
            @CurrentUser User user) {
        
        List<AnnouncementResponse> announcements = announcementService
                .searchAnnouncements(user.getCollegeId(), q);
        return ResponseEntity.ok(ApiResponse.success(announcements));
    }
}
