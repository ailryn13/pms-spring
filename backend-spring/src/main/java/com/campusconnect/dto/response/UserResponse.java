package com.campusconnect.dto.response;

import lombok.Builder;
import lombok.Data;

/**
 * User Response DTO for current user endpoint.
 */
@Data
@Builder
public class UserResponse {

    private Long id;
    private String email;
    private String fullName;
    private String role;
    private String collegeId;
    private String assignedDepartment;
    private Boolean isActive;
}
