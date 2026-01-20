package com.campusconnect.dto.request;

import com.campusconnect.model.College;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for college creation/update.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CollegeRequest {

    @NotBlank(message = "College ID is required")
    @Size(max = 50, message = "College ID must not exceed 50 characters")
    private String collegeId;

    @NotBlank(message = "College name is required")
    @Size(max = 200, message = "College name must not exceed 200 characters")
    private String name;

    @Email(message = "Invalid email format")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    private String email;

    @Size(max = 20, message = "Phone must not exceed 20 characters")
    private String phone;

    @Size(max = 500, message = "Address must not exceed 500 characters")
    private String address;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @Size(max = 100, message = "State must not exceed 100 characters")
    private String state;

    @Size(max = 100, message = "Country must not exceed 100 characters")
    private String country;

    @Size(max = 300, message = "Website must not exceed 300 characters")
    private String website;

    @Size(max = 500, message = "Logo URL must not exceed 500 characters")
    private String logoUrl;

    // Subscription status for updating college subscription
    private College.SubscriptionStatus subscriptionStatus;

    // Admin user fields for creating admin alongside college
    @Size(max = 200, message = "Admin name must not exceed 200 characters")
    private String adminName;

    @Email(message = "Invalid admin email format")
    @Size(max = 150, message = "Admin email must not exceed 150 characters")
    private String adminEmail;

    @Size(max = 100, message = "Admin username must not exceed 100 characters")
    private String adminUsername;

    @Size(min = 6, max = 100, message = "Admin password must be between 6 and 100 characters")
    private String adminPassword;
}
