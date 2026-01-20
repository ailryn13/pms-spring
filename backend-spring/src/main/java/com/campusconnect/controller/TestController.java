package com.campusconnect.controller;

import com.campusconnect.dto.request.ProctoringWarningRequest;
import com.campusconnect.dto.response.ApiResponse;
import com.campusconnect.dto.response.TestAttemptResponse;
import com.campusconnect.service.ProctoringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Test Controller - Assessment and proctoring.
 * 
 * As per PRD Section 4, Module B: Assessment & Proctoring.
 */
@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Assessment", description = "Test taking and proctoring endpoints")
public class TestController {
    
    private final ProctoringService proctoringService;
    
    @PostMapping("/start/{testId}")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Start test", description = "Start a test attempt")
    public ResponseEntity<ApiResponse<TestAttemptResponse>> startTest(
            @PathVariable Long testId,
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("collegeId") String collegeId) {
        
        TestAttemptResponse response = proctoringService.startTestAttempt(userId, testId, collegeId);
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("Test started", response));
    }
    
    /**
     * PROCTORING WARNING - As per PRD Section 4, Module B
     * 
     * Endpoint: POST /api/test/warning
     * Handles: Tab switches, copy/paste attempts, right-click, fullscreen exit
     */
    @PostMapping("/warning")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Report warning", description = "Report a proctoring violation (tab switch, etc.)")
    public ResponseEntity<ApiResponse<TestAttemptResponse>> reportWarning(
            @RequestParam Long attemptId,
            @RequestAttribute("collegeId") String collegeId,
            @RequestBody ProctoringWarningRequest request) {
        
        TestAttemptResponse response = proctoringService.handleWarning(attemptId, request, collegeId);
        
        String message;
        if (response.getIsDisqualified()) {
            message = "Test has been auto-submitted due to violations. " + response.getDisqualificationReason();
        } else {
            message = "Warning recorded. Remaining warnings: " + (3 - response.getTabSwitchCount());
        }
        
        return ResponseEntity.ok(ApiResponse.success(message, response));
    }
    
    @PostMapping("/submit/{attemptId}")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Submit test", description = "Submit test answers")
    public ResponseEntity<ApiResponse<TestAttemptResponse>> submitTest(
            @PathVariable Long attemptId,
            @RequestAttribute("collegeId") String collegeId,
            @RequestParam Integer score) {
        
        TestAttemptResponse response = proctoringService.submitTest(attemptId, score, collegeId);
        return ResponseEntity.ok(ApiResponse.success("Test submitted successfully", response));
    }
    
    @GetMapping("/attempt/{attemptId}")
    @Operation(summary = "Get attempt", description = "Get test attempt details")
    public ResponseEntity<ApiResponse<TestAttemptResponse>> getAttempt(
            @PathVariable Long attemptId,
            @RequestAttribute("collegeId") String collegeId) {
        
        TestAttemptResponse response = proctoringService.getAttempt(attemptId, collegeId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
