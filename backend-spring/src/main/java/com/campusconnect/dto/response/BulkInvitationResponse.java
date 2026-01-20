package com.campusconnect.dto.response;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkInvitationResponse {
    
    private Integer totalProcessed;
    private Integer successCount;
    private Integer failureCount;
    private List<InvitationResponse> successful;
    private List<FailedInvitation> failed;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class FailedInvitation {
        private String email;
        private String fullName;
        private String reason;
    }
}
