package com.campusconnect.service;

import com.campusconnect.dto.request.BulkInvitationRequest;
import com.campusconnect.dto.request.InvitationRequest;
import com.campusconnect.dto.response.BulkInvitationResponse;
import com.campusconnect.dto.response.InvitationResponse;
import com.campusconnect.dto.response.PagedResponse;
import com.campusconnect.exception.ResourceNotFoundException;
import com.campusconnect.model.Invitation;
import com.campusconnect.model.Invitation.InvitationStatus;
import com.campusconnect.model.User;
import com.campusconnect.repository.InvitationRepository;
import com.campusconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class InvitationService {
    
    private final InvitationRepository invitationRepository;
    private final UserRepository userRepository;
    
    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;
    
    /**
     * Create single invitation
     */
    public InvitationResponse createInvitation(InvitationRequest request, User user) {
        // Check if user already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("A user with this email already exists");
        }
        
        // Check for pending invitation
        if (invitationRepository.existsByEmailAndStatusAndExpiresAtAfter(
                request.getEmail(), InvitationStatus.PENDING, LocalDateTime.now())) {
            throw new IllegalArgumentException("An active invitation already exists for this email");
        }
        
        Invitation invitation = Invitation.builder()
                .email(request.getEmail())
                .fullName(request.getFullName())
                .rollNumber(request.getRollNumber())
                .department(request.getDepartment())
                .collegeId(user.getCollegeId())
                .createdById(user.getId())
                .expiresAt(LocalDateTime.now().plusHours(48))
                .build();
        
        invitation.generateToken();
        invitation = invitationRepository.save(invitation);
        
        log.info("Created invitation for: {} by user: {}", request.getEmail(), user.getEmail());
        
        // TODO: Send email notification
        
        return InvitationResponse.fromEntity(invitation, frontendUrl);
    }
    
    /**
     * Create bulk invitations
     */
    public BulkInvitationResponse createBulkInvitations(BulkInvitationRequest request, User user) {
        List<InvitationResponse> successful = new ArrayList<>();
        List<BulkInvitationResponse.FailedInvitation> failed = new ArrayList<>();
        
        for (InvitationRequest invRequest : request.getInvitations()) {
            try {
                InvitationResponse response = createInvitation(invRequest, user);
                successful.add(response);
            } catch (Exception e) {
                failed.add(BulkInvitationResponse.FailedInvitation.builder()
                        .email(invRequest.getEmail())
                        .fullName(invRequest.getFullName())
                        .reason(e.getMessage())
                        .build());
            }
        }
        
        return BulkInvitationResponse.builder()
                .totalProcessed(request.getInvitations().size())
                .successCount(successful.size())
                .failureCount(failed.size())
                .successful(successful)
                .failed(failed)
                .build();
    }
    
    /**
     * Get all invitations for a college
     */
    @Transactional(readOnly = true)
    public List<InvitationResponse> getAllInvitations(String collegeId) {
        return invitationRepository.findByCollegeIdOrderByCreatedAtDesc(collegeId).stream()
                .map(inv -> InvitationResponse.fromEntity(inv, frontendUrl))
                .collect(Collectors.toList());
    }
    
    /**
     * Get invitations with pagination
     */
    @Transactional(readOnly = true)
    public PagedResponse<InvitationResponse> getInvitationsPage(String collegeId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Invitation> invitationsPage = invitationRepository.findByCollegeId(collegeId, pageable);
        
        List<InvitationResponse> invitations = invitationsPage.getContent().stream()
                .map(inv -> InvitationResponse.fromEntity(inv, frontendUrl))
                .collect(Collectors.toList());
        
        return PagedResponse.<InvitationResponse>builder()
                .content(invitations)
                .page(page)
                .size(size)
                .totalElements(invitationsPage.getTotalElements())
                .totalPages(invitationsPage.getTotalPages())
                .last(invitationsPage.isLast())
                .build();
    }
    
    /**
     * Get invitations by status
     */
    @Transactional(readOnly = true)
    public List<InvitationResponse> getInvitationsByStatus(String collegeId, InvitationStatus status) {
        return invitationRepository.findByCollegeIdAndStatus(collegeId, status).stream()
                .map(inv -> InvitationResponse.fromEntity(inv, frontendUrl))
                .collect(Collectors.toList());
    }
    
    /**
     * Get invitation by token
     */
    @Transactional(readOnly = true)
    public InvitationResponse getInvitationByToken(String token) {
        Invitation invitation = invitationRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid invitation token"));
        
        return InvitationResponse.fromEntity(invitation, frontendUrl);
    }
    
    /**
     * Verify invitation token
     */
    @Transactional(readOnly = true)
    public Invitation verifyToken(String token) {
        Invitation invitation = invitationRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid invitation token"));
        
        if (!invitation.isValid()) {
            throw new IllegalArgumentException("Invitation has expired or already been used");
        }
        
        return invitation;
    }
    
    /**
     * Mark invitation as used
     */
    public void markInvitationAsUsed(String token, Long userId) {
        Invitation invitation = invitationRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid invitation token"));
        
        invitation.markAsUsed(userId);
        invitationRepository.save(invitation);
        log.info("Marked invitation {} as used by user {}", invitation.getId(), userId);
    }
    
    /**
     * Resend invitation email
     */
    public InvitationResponse resendInvitation(Long id, String collegeId) {
        Invitation invitation = invitationRepository.findById(id)
                .filter(inv -> inv.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found"));
        
        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new IllegalArgumentException("Can only resend pending invitations");
        }
        
        // Generate new token and extend expiry
        invitation.generateToken();
        invitation.setExpiresAt(LocalDateTime.now().plusHours(48));
        invitation.setResendCount(invitation.getResendCount() + 1);
        invitation.setEmailSent(false);
        
        invitation = invitationRepository.save(invitation);
        
        // TODO: Send email notification
        
        log.info("Resent invitation: {}", invitation.getId());
        
        return InvitationResponse.fromEntity(invitation, frontendUrl);
    }
    
    /**
     * Cancel invitation
     */
    public void cancelInvitation(Long id, String collegeId) {
        Invitation invitation = invitationRepository.findById(id)
                .filter(inv -> inv.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found"));
        
        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new IllegalArgumentException("Can only cancel pending invitations");
        }
        
        invitation.setStatus(InvitationStatus.CANCELLED);
        invitationRepository.save(invitation);
        log.info("Cancelled invitation: {}", id);
    }
    
    /**
     * Delete invitation
     */
    public void deleteInvitation(Long id, String collegeId) {
        Invitation invitation = invitationRepository.findById(id)
                .filter(inv -> inv.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found"));
        
        invitationRepository.delete(invitation);
        log.info("Deleted invitation: {}", id);
    }
    
    /**
     * Mark expired invitations
     */
    public int markExpiredInvitations() {
        int count = invitationRepository.markExpiredInvitations(LocalDateTime.now());
        if (count > 0) {
            log.info("Marked {} invitations as expired", count);
        }
        return count;
    }
    
    /**
     * Clean up old invitations
     */
    public int cleanupOldInvitations(int daysOld) {
        LocalDateTime before = LocalDateTime.now().minusDays(daysOld);
        int count = invitationRepository.deleteOldInvitations(before);
        if (count > 0) {
            log.info("Deleted {} old invitations", count);
        }
        return count;
    }
}
