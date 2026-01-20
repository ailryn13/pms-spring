package com.campusconnect.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkInvitationRequest {
    
    @NotEmpty(message = "At least one invitation is required")
    private List<InvitationRequest> invitations;
    
    @Builder.Default
    private Boolean sendEmail = true;
}
