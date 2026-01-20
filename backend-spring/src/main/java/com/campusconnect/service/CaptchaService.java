package com.campusconnect.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for generating and validating captchas.
 */
@Service
@Slf4j
public class CaptchaService {

    // In-memory store for captcha codes (use Redis in production)
    private static final Map<String, CaptchaEntry> captchaStore = new ConcurrentHashMap<>();
    private static final long CAPTCHA_TTL_MS = 5 * 60 * 1000; // 5 minutes
    private final Random random = new Random();

    public CaptchaResponse generateCaptcha() {
        // Generate 4-digit code
        String captchaCode = String.format("%04d", random.nextInt(10000));
        String captchaId = UUID.randomUUID().toString();

        // Store captcha with TTL
        captchaStore.put(captchaId, new CaptchaEntry(captchaCode, System.currentTimeMillis()));

        // Cleanup old entries
        cleanupExpiredCaptchas();

        log.debug("Generated captcha {} for id {}", captchaCode, captchaId);

        return new CaptchaResponse(captchaId, captchaCode);
    }

    public boolean validateCaptcha(String captchaId, String captchaInput) {
        if (captchaId == null || captchaInput == null) {
            return false;
        }

        CaptchaEntry entry = captchaStore.get(captchaId);

        if (entry == null) {
            return false;
        }

        // Check if expired
        if (System.currentTimeMillis() - entry.timestamp > CAPTCHA_TTL_MS) {
            captchaStore.remove(captchaId);
            return false;
        }

        boolean valid = entry.code.equals(captchaInput);

        // Remove captcha after validation attempt
        captchaStore.remove(captchaId);

        return valid;
    }

    private void cleanupExpiredCaptchas() {
        long now = System.currentTimeMillis();
        captchaStore.entrySet().removeIf(entry -> now - entry.getValue().timestamp > CAPTCHA_TTL_MS);
    }

    public record CaptchaResponse(String captchaId, String captchaCode) {
    }

    private record CaptchaEntry(String code, long timestamp) {
    }
}
