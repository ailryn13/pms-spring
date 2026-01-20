package com.campusconnect.service;

import com.campusconnect.dto.request.LoginRequest;
import com.campusconnect.dto.request.RegisterRequest;
import com.campusconnect.dto.response.AuthResponse;
import com.campusconnect.dto.response.UserResponse;
import com.campusconnect.exception.BadRequestException;
import com.campusconnect.exception.NotFoundException;
import com.campusconnect.model.User;
import com.campusconnect.repository.CollegeRepository;
import com.campusconnect.repository.UserRepository;
import com.campusconnect.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Authentication Service - Handles login, registration, token refresh.
 * 
 * As per PRD Section 4: RBAC with JWT
 * Roles: STUDENT, MODERATOR, ADMIN, SUPER_ADMIN
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final CollegeRepository collegeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final CaptchaService captchaService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Validate college exists (collegeId is the college code)
        if (!collegeRepository.existsByCode(request.getCollegeId())) {
            throw new NotFoundException("College not found");
        }

        // Check if email exists in this college
        if (userRepository.existsByEmailAndCollegeId(request.getEmail(), request.getCollegeId())) {
            throw new BadRequestException("Email already registered in this college");
        }

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .role(User.Role.STUDENT) // Default role
                .collegeId(request.getCollegeId())
                .isActive(true)
                .build();

        user = userRepository.save(user);
        log.info("User registered: {} with role {} in college {}", user.getEmail(), user.getRole(),
                user.getCollegeId());

        String accessToken = jwtTokenProvider.generateToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);

        return buildAuthResponse(user, accessToken, refreshToken);
    }

    public AuthResponse login(LoginRequest request) {
        // Validate Captcha
        if (!captchaService.validateCaptcha(request.getCaptchaId(), request.getCaptchaInput())) {
            throw new BadRequestException("Invalid or expired captcha");
        }

        String authKey;
        if (request.getCollegeId() != null && !request.getCollegeId().trim().isEmpty()) {
            authKey = request.getEmail() + ":" + request.getCollegeId();
        } else {
            // Global login (Super Admin)
            authKey = request.getEmail();
        }

        log.debug("Attempting login for authKey: {}", authKey);

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authKey, request.getPassword()));
            log.debug("Authentication successful for: {}", authKey);
        } catch (Exception e) {
            log.error("Authentication failed for {}: {} - {}", authKey, e.getClass().getName(), e.getMessage());
            throw e;
        }

        User user;
        if (request.getCollegeId() != null && !request.getCollegeId().trim().isEmpty()) {
            user = userRepository.findByEmailAndCollegeId(request.getEmail(), request.getCollegeId())
                    .orElseThrow(() -> new NotFoundException("User not found"));
        } else {
            // Global lookup
            user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new NotFoundException("User not found"));

            // Verify global access is allowed only for SUPER_ADMIN
            if (user.getRole() != User.Role.SUPER_ADMIN) {
                throw new BadRequestException("College ID is required for non-Super Admin users");
            }
        }

        if (!user.getIsActive()) {
            throw new BadRequestException("Account is deactivated");
        }

        String accessToken = jwtTokenProvider.generateToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);

        log.info("User logged in: {} in college {}", user.getEmail(), user.getCollegeId());

        return buildAuthResponse(user, accessToken, refreshToken);
    }

    public AuthResponse refreshToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new BadRequestException("Invalid or expired refresh token");
        }

        Long userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        String newAccessToken = jwtTokenProvider.generateToken(user);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(user);

        return buildAuthResponse(user, newAccessToken, newRefreshToken);
    }

    @Transactional
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        log.info("Password changed for user: {}", userId);
    }

    /**
     * Create moderator/admin account - Admin only
     */
    @Transactional
    public AuthResponse createStaffUser(RegisterRequest request, User.Role role, String collegeId) {
        if (role == User.Role.SUPER_ADMIN) {
            throw new BadRequestException("Cannot create Super Admin through this endpoint");
        }

        if (userRepository.existsByEmailAndCollegeId(request.getEmail(), collegeId)) {
            throw new BadRequestException("Email already registered in this college");
        }

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .role(role)
                .collegeId(collegeId)
                .isActive(true)
                .build();

        user = userRepository.save(user);
        log.info("Staff user created: {} with role {} in college {}", user.getEmail(), role, collegeId);

        String accessToken = jwtTokenProvider.generateToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);

        return buildAuthResponse(user, accessToken, refreshToken);
    }

    private AuthResponse buildAuthResponse(User user, String accessToken, String refreshToken) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getAccessTokenExpirationMs())
                .userId(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().name())
                .collegeId(user.getCollegeId())
                .build();
    }

    /**
     * Get current user info from authentication token.
     * Used for token validation on page load.
     */
    public UserResponse getCurrentUser(Authentication authentication) {
        String username = authentication.getName();

        // Username could be email or email:collegeId
        String email = username.contains(":") ? username.split(":")[0] : username;

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().name())
                .collegeId(user.getCollegeId())
                .assignedDepartment(user.getAssignedDepartment())
                .isActive(user.getIsActive())
                .build();
    }
}
