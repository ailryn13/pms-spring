package com.campusconnect.dto.response;

import com.campusconnect.model.Invitation;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvitationResponse {
    
    private Long id;
    private String email;
    private String fullName;
    private String rollNumber;
    private String department;
    private String collegeId;
    private String token;
    private Invitation.InvitationStatus status;
    private LocalDateTime expiresAt;
    private LocalDateTime usedAt;
    private Long usedById;
    private Boolean emailSent;
    private LocalDateTime emailSentAt;
    private Integer resendCount;
    private Long createdById;
    private LocalDateTime createdAt;
    private String registrationLink;
    
    public static InvitationResponse fromEntity(Invitation invitation, String baseUrl) {
        return InvitationResponse.builder()
                .id(invitation.getId())
                .email(invitation.getEmail())
                .fullName(invitation.getFullName())
                .rollNumber(invitation.getRollNumber())
                .department(invitation.getDepartment())
                .collegeId(invitation.getCollegeId())
                .token(invitation.getToken())
                .status(invitation.getStatus())
                .expiresAt(invitation.getExpiresAt())
                .usedAt(invitation.getUsedAt())
                .usedById(invitation.getUsedById())
                .emailSent(invitation.getEmailSent())
                .emailSentAt(invitation.getEmailSentAt())
                .resendCount(invitation.getResendCount())
                .createdById(invitation.getCreatedById())
                .createdAt(invitation.getCreatedAt())
                .registrationLink(invitation.getRegistrationLink(baseUrl))
                .build();
    }
}
