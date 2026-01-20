package com.campusconnect.service;

import com.campusconnect.dto.request.ChangePasswordRequest;
import com.campusconnect.dto.request.ForgotPasswordRequest;
import com.campusconnect.dto.request.ResetPasswordRequest;
import com.campusconnect.exception.ResourceNotFoundException;
import com.campusconnect.model.PasswordResetToken;
import com.campusconnect.model.User;
import com.campusconnect.repository.PasswordResetTokenRepository;
import com.campusconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PasswordService {
    
    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;
    
    /**
     * Request password reset
     */
    public void requestPasswordReset(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + request.getEmail()));
        
        // Delete any existing tokens for this user
        passwordResetTokenRepository.deleteByUserId(user.getId());
        
        // Create new token
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .expiresAt(LocalDateTime.now().plusHours(1)) // Token valid for 1 hour
                .build();
        
        resetToken.generateToken();
        passwordResetTokenRepository.save(resetToken);
        
        // Generate reset link
        String resetLink = frontendUrl + "/reset-password?token=" + resetToken.getToken();
        
        // TODO: Send email with reset link
        log.info("Password reset requested for: {}. Reset link: {}", user.getEmail(), resetLink);
    }
    
    /**
     * Validate reset token
     */
    @Transactional(readOnly = true)
    public boolean validateResetToken(String token) {
        return passwordResetTokenRepository.findValidToken(token, LocalDateTime.now())
                .map(PasswordResetToken::isValid)
                .orElse(false);
    }
    
    /**
     * Reset password with token
     */
    public void resetPassword(ResetPasswordRequest request) {
        // Validate passwords match
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        
        // Find and validate token
        PasswordResetToken resetToken = passwordResetTokenRepository.findValidToken(request.getToken(), LocalDateTime.now())
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired reset token"));
        
        if (!resetToken.isValid()) {
            throw new IllegalArgumentException("Invalid or expired reset token");
        }
        
        // Get user and update password
        User user = userRepository.findById(resetToken.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        
        // Mark token as used
        resetToken.markAsUsed();
        passwordResetTokenRepository.save(resetToken);
        
        log.info("Password reset successful for user: {}", user.getEmail());
    }
    
    /**
     * Change password (for authenticated user)
     */
    public void changePassword(ChangePasswordRequest request, User user) {
        // Validate passwords match
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("New passwords do not match");
        }
        
        // Validate current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        
        // Validate new password is different from current
        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("New password must be different from current password");
        }
        
        // Update password
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        
        log.info("Password changed for user: {}", user.getEmail());
    }
    
    /**
     * Clean up expired tokens
     */
    public int cleanupExpiredTokens() {
        int deleted = passwordResetTokenRepository.deleteExpiredTokens(LocalDateTime.now());
        if (deleted > 0) {
            log.info("Deleted {} expired password reset tokens", deleted);
        }
        return deleted;
    }
}
