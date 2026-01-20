package com.campusconnect.service;

import com.campusconnect.dto.request.CollegeRequest;
import com.campusconnect.dto.response.CollegeResponse;
import com.campusconnect.exception.ResourceNotFoundException;
import com.campusconnect.model.College;
import com.campusconnect.model.User;
import com.campusconnect.repository.CollegeRepository;
import com.campusconnect.repository.StudentRepository;
import com.campusconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for Super Admin operations.
 * Handles cross-college management functionality.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SuperAdminService {

    private final CollegeRepository collegeRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final AuditService auditService;
    private final PasswordEncoder passwordEncoder;

    /**
     * Get all active colleges with pagination
     */
    @Transactional(readOnly = true)
    public Page<CollegeResponse> getAllColleges(Pageable pageable) {
        return collegeRepository.findByIsActiveTrue(pageable)
                .map(this::toCollegeResponse);
    }

    /**
     * Get college by ID (code)
     */
    @Transactional(readOnly = true)
    public CollegeResponse getCollegeById(String collegeCode) {
        College college = collegeRepository.findByCode(collegeCode)
                .orElseThrow(() -> new ResourceNotFoundException("College", "code", collegeCode));
        return toCollegeResponse(college);
    }

    /**
     * Create a new college with optional admin user
     */
    public CollegeResponse createCollege(CollegeRequest request, User superAdmin) {
        if (collegeRepository.existsByCode(request.getCollegeId())) {
            throw new IllegalArgumentException("College ID already exists: " + request.getCollegeId());
        }

        // Check if admin email already exists
        if (request.getAdminEmail() != null && userRepository.existsByEmail(request.getAdminEmail())) {
            throw new IllegalArgumentException("Admin email already exists: " + request.getAdminEmail());
        }

        College college = College.builder()
                .code(request.getCollegeId())
                .name(request.getName())
                .contactEmail(request.getEmail())
                .contactPhone(request.getPhone())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .website(request.getWebsite())
                .logoUrl(request.getLogoUrl())
                .isActive(true)
                .subscriptionStatus(request.getSubscriptionStatus() != null ? request.getSubscriptionStatus()
                        : College.SubscriptionStatus.TRIAL)
                .build();

        College saved = collegeRepository.save(college);

        // Create admin user if admin details are provided
        User adminUser = null;
        if (request.getAdminEmail() != null && request.getAdminPassword() != null) {
            adminUser = User.builder()
                    .email(request.getAdminEmail())
                    .fullName(request.getAdminName() != null ? request.getAdminName() : "College Admin")
                    .passwordHash(passwordEncoder.encode(request.getAdminPassword()))
                    .role(User.Role.ADMIN)
                    .collegeId(saved.getCode())
                    .isActive(true)
                    .isLocked(false)
                    .failedLoginAttempts(0)
                    .build();
            userRepository.save(adminUser);
            log.info("Created admin user: {} for college: {}", adminUser.getEmail(), saved.getCode());
        }

        auditService.logSystemAction("COLLEGE_CREATED", "College", saved.getCode(),
                null, "SUPER_ADMIN", "Created college: " + saved.getName());

        log.info("Created new college: {} by super admin: {}", saved.getCode(), superAdmin.getEmail());

        return toCollegeResponse(saved);
    }

    /**
     * Update college
     */
    public CollegeResponse updateCollege(String collegeCode, CollegeRequest request, User superAdmin) {
        College college = collegeRepository.findByCode(collegeCode)
                .orElseThrow(() -> new ResourceNotFoundException("College", "code", collegeCode));

        if (request.getName() != null)
            college.setName(request.getName());
        if (request.getEmail() != null)
            college.setContactEmail(request.getEmail());
        if (request.getPhone() != null)
            college.setContactPhone(request.getPhone());
        if (request.getAddress() != null)
            college.setAddress(request.getAddress());
        if (request.getCity() != null)
            college.setCity(request.getCity());
        if (request.getState() != null)
            college.setState(request.getState());
        if (request.getWebsite() != null)
            college.setWebsite(request.getWebsite());
        if (request.getLogoUrl() != null)
            college.setLogoUrl(request.getLogoUrl());
        if (request.getSubscriptionStatus() != null)
            college.setSubscriptionStatus(request.getSubscriptionStatus());

        College saved = collegeRepository.save(college);

        auditService.logSystemAction("COLLEGE_UPDATED", "College", saved.getCode(),
                null, "SUPER_ADMIN", "Updated college: " + saved.getName());

        log.info("Updated college: {} by super admin: {}", collegeCode, superAdmin.getEmail());

        return toCollegeResponse(saved);
    }

    /**
     * Activate a college
     */
    public CollegeResponse activateCollege(String collegeCode, User superAdmin) {
        College college = collegeRepository.findByCode(collegeCode)
                .orElseThrow(() -> new ResourceNotFoundException("College", "code", collegeCode));

        college.setIsActive(true);
        College saved = collegeRepository.save(college);

        auditService.logSystemAction("COLLEGE_ACTIVATED", "College", collegeCode,
                null, "SUPER_ADMIN", "Activated college: " + college.getName());

        log.info("Activated college: {} by super admin: {}", collegeCode, superAdmin.getEmail());

        return toCollegeResponse(saved);
    }

    /**
     * Deactivate a college
     */
    public CollegeResponse deactivateCollege(String collegeCode, User superAdmin) {
        College college = collegeRepository.findByCode(collegeCode)
                .orElseThrow(() -> new ResourceNotFoundException("College", "code", collegeCode));

        college.setIsActive(false);
        College saved = collegeRepository.save(college);

        auditService.logSystemAction("COLLEGE_DEACTIVATED", "College", collegeCode,
                null, "SUPER_ADMIN", "Deactivated college: " + college.getName());

        log.info("Deactivated college: {} by super admin: {}", collegeCode, superAdmin.getEmail());

        return toCollegeResponse(saved);
    }

    /**
     * Delete college (soft delete via deactivation)
     */
    public void deleteCollege(String collegeCode, User superAdmin) {
        College college = collegeRepository.findByCode(collegeCode)
                .orElseThrow(() -> new ResourceNotFoundException("College", "code", collegeCode));

        // Soft delete - just deactivate
        college.setIsActive(false);
        collegeRepository.save(college);

        auditService.logSystemAction("COLLEGE_DELETED", "College", collegeCode,
                null, "SUPER_ADMIN", "Deleted college: " + college.getName());

        log.info("Deleted (deactivated) college: {} by super admin: {}", collegeCode, superAdmin.getEmail());
    }

    /**
     * Get system-wide statistics
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getSystemStats() {
        Map<String, Object> stats = new HashMap<>();

        // Count only active colleges for display
        long activeColleges = collegeRepository.countByIsActiveTrue();
        long allColleges = collegeRepository.count();
        long totalUsers = userRepository.count();
        long totalStudents = studentRepository.count();

        // Return active colleges as the primary count (what users see)
        stats.put("totalColleges", activeColleges);
        stats.put("activeColleges", activeColleges);
        stats.put("inactiveColleges", allColleges - activeColleges);
        stats.put("totalUsers", totalUsers);
        stats.put("totalStudents", totalStudents);

        // Per-role stats
        Map<String, Long> usersByRole = new HashMap<>();
        for (User.Role role : User.Role.values()) {
            usersByRole.put(role.name(), userRepository.countByRole(role));
        }
        stats.put("usersByRole", usersByRole);

        return stats;
    }

    /**
     * Get college statistics
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getCollegeStats(String collegeCode) {
        College college = collegeRepository.findByCode(collegeCode)
                .orElseThrow(() -> new ResourceNotFoundException("College", "code", collegeCode));

        Map<String, Object> stats = new HashMap<>();
        stats.put("collegeName", college.getName());
        stats.put("collegeId", college.getCode());
        stats.put("isActive", college.getIsActive());

        long totalStudents = studentRepository.countByCollegeId(collegeCode);
        long verifiedStudents = studentRepository.countByCollegeIdAndIsVerifiedTrue(collegeCode);
        long placedStudents = studentRepository.countByCollegeIdAndIsPlacedTrue(collegeCode);

        stats.put("totalStudents", totalStudents);
        stats.put("verifiedStudents", verifiedStudents);
        stats.put("placedStudents", placedStudents);
        stats.put("pendingVerification", totalStudents - verifiedStudents);

        if (totalStudents > 0) {
            stats.put("placementRate", (placedStudents * 100.0) / totalStudents);
            stats.put("verificationRate", (verifiedStudents * 100.0) / totalStudents);
        } else {
            stats.put("placementRate", 0.0);
            stats.put("verificationRate", 0.0);
        }

        return stats;
    }

    /**
     * Get all users across all colleges
     */
    @Transactional(readOnly = true)
    public Page<Map<String, Object>> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(user -> {
                    Map<String, Object> userMap = new HashMap<>();
                    userMap.put("id", user.getId());
                    userMap.put("email", user.getEmail());
                    userMap.put("role", user.getRole().name());
                    userMap.put("isActive", user.getIsActive());
                    userMap.put("collegeId", user.getCollegeId());
                    userMap.put("createdAt", user.getCreatedAt());
                    return userMap;
                });
    }

    /**
     * Search active colleges
     */
    @Transactional(readOnly = true)
    public List<CollegeResponse> searchColleges(String query) {
        return collegeRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(query, query)
                .stream()
                .filter(College::getIsActive) // Only return active colleges
                .map(this::toCollegeResponse)
                .collect(Collectors.toList());
    }

    private CollegeResponse toCollegeResponse(College college) {
        return CollegeResponse.fromEntity(college);
    }
}
