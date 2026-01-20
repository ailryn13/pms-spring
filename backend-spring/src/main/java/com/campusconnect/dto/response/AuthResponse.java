package com.campusconnect.dto.response;

import lombok.Builder;
import lombok.Data;

/**
 * Authentication Response DTO.
 */
@Data
@Builder
public class AuthResponse {
    
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private Long expiresIn;
    private Long userId;
    private String email;
    private String fullName;
    private String role;
    private String collegeId;
}
