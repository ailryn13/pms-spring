package com.campusconnect.service;

import com.campusconnect.dto.request.LoginRequest;
import com.campusconnect.dto.response.AuthResponse;
import com.campusconnect.exception.BadRequestException;
import com.campusconnect.model.User;
import com.campusconnect.repository.CollegeRepository;
import com.campusconnect.repository.UserRepository;
import com.campusconnect.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CollegeRepository collegeRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private CaptchaService captchaService;

    @InjectMocks
    private AuthService authService;

    private User student;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        student = User.builder()
                .id(1L)
                .email("test@example.com")
                .passwordHash("encodedPassword")
                .fullName("Test Student")
                .role(User.Role.STUDENT)
                .collegeId("TEST-COLLEGE")
                .isActive(true)
                .build();

        loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("password");
        loginRequest.setCollegeId("TEST-COLLEGE");
        loginRequest.setCaptchaId("captcha-uuid");
        loginRequest.setCaptchaInput("1234");
    }

    @Test
    void login_ShouldSucceed_WhenCaptchaIsValidAndCredentialsCorrect() {
        // Arrange
        when(captchaService.validateCaptcha("captcha-uuid", "1234")).thenReturn(true);
        when(userRepository.findByEmailAndCollegeId("test@example.com", "TEST-COLLEGE"))
                .thenReturn(Optional.of(student));
        when(jwtTokenProvider.generateToken(any(User.class))).thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken(any(User.class))).thenReturn("refresh-token");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(null);

        // Act
        AuthResponse response = authService.login(loginRequest);

        // Assert
        assertNotNull(response);
        assertEquals("test@example.com", response.getEmail());
        assertEquals("access-token", response.getAccessToken());
        verify(captchaService).validateCaptcha("captcha-uuid", "1234");
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void login_ShouldFail_WhenCaptchaIsInvalid() {
        // Arrange
        when(captchaService.validateCaptcha("captcha-uuid", "1234")).thenReturn(false);

        // Act & Assert
        assertThrows(BadRequestException.class, () -> authService.login(loginRequest));
        verify(authenticationManager, never()).authenticate(any());
    }

    @Test
    void login_ShouldFail_WhenCaptchaIsMissing() {
        // Arrange
        loginRequest.setCaptchaId(null);
        when(captchaService.validateCaptcha(null, "1234")).thenReturn(false);

        // Act & Assert
        assertThrows(BadRequestException.class, () -> authService.login(loginRequest));
        verify(authenticationManager, never()).authenticate(any());
    }
}
