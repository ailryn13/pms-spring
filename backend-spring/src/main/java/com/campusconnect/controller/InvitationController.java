package com.campusconnect.controller;

import com.campusconnect.dto.request.BulkInvitationRequest;
import com.campusconnect.dto.request.InvitationRequest;
import com.campusconnect.dto.response.ApiResponse;
import com.campusconnect.dto.response.BulkInvitationResponse;
import com.campusconnect.dto.response.InvitationResponse;
import com.campusconnect.dto.response.PagedResponse;
import com.campusconnect.model.Invitation.InvitationStatus;
import com.campusconnect.model.User;
import com.campusconnect.security.CurrentUser;
import com.campusconnect.service.InvitationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/invitations")
@RequiredArgsConstructor
@Tag(name = "Invitations", description = "Student invitation management APIs")
public class InvitationController {
    
    private final InvitationService invitationService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Create single invitation")
    public ResponseEntity<ApiResponse<InvitationResponse>> createInvitation(
            @Valid @RequestBody InvitationRequest request,
            @CurrentUser User user) {
        
        InvitationResponse invitation = invitationService.createInvitation(request, user);
        return ResponseEntity.ok(ApiResponse.success("Invitation created successfully", invitation));
    }
    
    @PostMapping("/bulk")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Create bulk invitations")
    public ResponseEntity<ApiResponse<BulkInvitationResponse>> createBulkInvitations(
            @Valid @RequestBody BulkInvitationRequest request,
            @CurrentUser User user) {
        
        BulkInvitationResponse result = invitationService.createBulkInvitations(request, user);
        return ResponseEntity.ok(ApiResponse.success("Bulk invitations processed", result));
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Get all invitations")
    public ResponseEntity<ApiResponse<List<InvitationResponse>>> getAllInvitations(
            @CurrentUser User user) {
        
        List<InvitationResponse> invitations = invitationService.getAllInvitations(user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success(invitations));
    }
    
    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Get invitations with pagination")
    public ResponseEntity<ApiResponse<PagedResponse<InvitationResponse>>> getInvitationsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @CurrentUser User user) {
        
        PagedResponse<InvitationResponse> invitations = invitationService
                .getInvitationsPage(user.getCollegeId(), page, size);
        return ResponseEntity.ok(ApiResponse.success(invitations));
    }
    
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Get invitations by status")
    public ResponseEntity<ApiResponse<List<InvitationResponse>>> getInvitationsByStatus(
            @PathVariable InvitationStatus status,
            @CurrentUser User user) {
        
        List<InvitationResponse> invitations = invitationService
                .getInvitationsByStatus(user.getCollegeId(), status);
        return ResponseEntity.ok(ApiResponse.success(invitations));
    }
    
    @GetMapping("/verify/{token}")
    @Operation(summary = "Verify invitation token (public)")
    public ResponseEntity<ApiResponse<InvitationResponse>> verifyToken(@PathVariable String token) {
        InvitationResponse invitation = invitationService.getInvitationByToken(token);
        return ResponseEntity.ok(ApiResponse.success(invitation));
    }
    
    @PostMapping("/{id}/resend")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Resend invitation email")
    public ResponseEntity<ApiResponse<InvitationResponse>> resendInvitation(
            @PathVariable Long id,
            @CurrentUser User user) {
        
        InvitationResponse invitation = invitationService.resendInvitation(id, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success("Invitation resent successfully", invitation));
    }
    
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Cancel invitation")
    public ResponseEntity<ApiResponse<Void>> cancelInvitation(
            @PathVariable Long id,
            @CurrentUser User user) {
        
        invitationService.cancelInvitation(id, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success("Invitation cancelled", null));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete invitation")
    public ResponseEntity<ApiResponse<Void>> deleteInvitation(
            @PathVariable Long id,
            @CurrentUser User user) {
        
        invitationService.deleteInvitation(id, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success("Invitation deleted", null));
    }
}
