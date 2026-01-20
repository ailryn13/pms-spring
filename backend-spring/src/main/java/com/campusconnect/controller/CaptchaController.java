package com.campusconnect.controller;

import com.campusconnect.dto.response.ApiResponse;
import com.campusconnect.service.CaptchaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Captcha Controller - Simple numeric captcha generation and validation.
 * 
 * Generates 4-digit captcha codes for login security.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Authentication and authorization endpoints")
public class CaptchaController {

    private final CaptchaService captchaService;

    @GetMapping("/captcha")
    @Operation(summary = "Generate captcha", description = "Generate a 4-digit captcha code for login")
    public ResponseEntity<ApiResponse<CaptchaService.CaptchaResponse>> generateCaptcha() {
        return ResponseEntity.ok(ApiResponse.success(captchaService.generateCaptcha()));
    }

    @PostMapping("/captcha/validate")
    @Operation(summary = "Validate captcha", description = "Validate a captcha code")
    public ResponseEntity<ApiResponse<Boolean>> validateCaptcha(
            @RequestParam String captchaId,
            @RequestParam String captchaInput) {

        boolean valid = captchaService.validateCaptcha(captchaId, captchaInput);
        return ResponseEntity.ok(ApiResponse.success(valid ? "Valid" : "Invalid", valid));
    }
}
