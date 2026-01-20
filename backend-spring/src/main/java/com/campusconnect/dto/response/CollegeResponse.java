package com.campusconnect.dto.response;

import com.campusconnect.model.College;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CollegeResponse {
    
    private Long id;
    private String code;
    private String name;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String contactEmail;
    private String contactPhone;
    private String website;
    private String logoUrl;
    private College.SubscriptionStatus subscriptionStatus;
    private LocalDateTime subscriptionExpiresAt;
    private Integer maxStudents;
    private Boolean isActive;
    private LocalDateTime createdAt;
    
    public static CollegeResponse fromEntity(College college) {
        return CollegeResponse.builder()
                .id(college.getId())
                .code(college.getCode())
                .name(college.getName())
                .address(college.getAddress())
                .city(college.getCity())
                .state(college.getState())
                .pincode(college.getPincode())
                .contactEmail(college.getContactEmail())
                .contactPhone(college.getContactPhone())
                .website(college.getWebsite())
                .logoUrl(college.getLogoUrl())
                .subscriptionStatus(college.getSubscriptionStatus())
                .subscriptionExpiresAt(college.getSubscriptionExpiresAt())
                .maxStudents(college.getMaxStudents())
                .isActive(college.getIsActive())
                .createdAt(college.getCreatedAt())
                .build();
    }
}
