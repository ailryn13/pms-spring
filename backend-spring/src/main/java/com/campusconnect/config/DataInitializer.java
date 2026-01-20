package com.campusconnect.config;

import com.campusconnect.model.College;
import com.campusconnect.model.User;
import com.campusconnect.repository.CollegeRepository;
import com.campusconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Data Initializer for local development.
 * 
 * Creates default Super Admin and Test College on startup.
 * 
 * Production Note: In production, use Flyway migrations (db/migration/*.sql)
 * instead of this initializer. This is only for local development convenience.
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
@Profile("local")
public class DataInitializer {

    private final PasswordEncoder passwordEncoder;

    // Production-standard password (should be changed on first login)
    private static final String SUPER_ADMIN_EMAIL = "superadmin@campus.com";
    private static final String SUPER_ADMIN_PASSWORD = "SuperAdmin@123";

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, CollegeRepository collegeRepository) {
        return args -> {
            // Create test college if not exists
            if (!collegeRepository.existsByCode("COL001")) {
                College college = College.builder()
                        .code("COL001")
                        .name("Test College")
                        .contactEmail("admin@testcollege.edu")
                        .contactPhone("9876543210")
                        .website("https://testcollege.edu")
                        .city("Test City")
                        .state("Test State")
                        .address("123 Test St")
                        .pincode("123456")
                        .isActive(true)
                        .subscriptionStatus(College.SubscriptionStatus.ACTIVE)
                        .build();
                collegeRepository.save(college);
                log.info("Created test college: {}", college.getCode());
            }

            // Create Super Admin if not exists
            if (!userRepository.existsByEmail(SUPER_ADMIN_EMAIL)) {
                String encodedPassword = passwordEncoder.encode(SUPER_ADMIN_PASSWORD);

                User superAdmin = User.builder()
                        .email(SUPER_ADMIN_EMAIL)
                        .fullName("Super Administrator")
                        .passwordHash(encodedPassword)
                        .role(User.Role.SUPER_ADMIN)
                        .isActive(true)
                        .isLocked(false)
                        .failedLoginAttempts(0)
                        .collegeId(null) // Super Admin has no college
                        .build();
                userRepository.save(superAdmin);

                log.info("========================================");
                log.info("SUPER ADMIN CREATED");
                log.info("Email: {}", SUPER_ADMIN_EMAIL);
                log.info("Password: {}", SUPER_ADMIN_PASSWORD);
                log.info("BCrypt Hash: {}", encodedPassword);
                log.info("Change this password immediately in production!");
                log.info("========================================");
            } else {
                log.info("Super Admin already exists: {}", SUPER_ADMIN_EMAIL);
            }
        };
    }
}
