package com.campusconnect.controller;

import com.campusconnect.dto.response.ApiResponse;
import com.campusconnect.dto.response.StudentResponse;
import com.campusconnect.model.User;
import com.campusconnect.security.CurrentUser;
import com.campusconnect.service.EligibilityService;
import com.campusconnect.service.EligibilityService.EligibilityResult;
import com.campusconnect.service.EligibilityService.IneligibleStudent;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/eligibility")
@RequiredArgsConstructor
@Tag(name = "Eligibility", description = "Eligibility checking APIs")
public class EligibilityController {
    
    private final EligibilityService eligibilityService;
    
    @GetMapping("/check/{studentId}/job/{jobDriveId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR', 'STUDENT')")
    @Operation(summary = "Check if student is eligible for a job drive")
    public ResponseEntity<ApiResponse<EligibilityResult>> checkEligibility(
            @PathVariable Long studentId,
            @PathVariable Long jobDriveId,
            @CurrentUser User user) {
        
        EligibilityResult result = eligibilityService.checkEligibility(studentId, jobDriveId, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success(result));
    }
    
    @GetMapping("/job/{jobDriveId}/eligible-students")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Get all eligible students for a job drive")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> getEligibleStudents(
            @PathVariable Long jobDriveId,
            @CurrentUser User user) {
        
        List<StudentResponse> students = eligibilityService.getEligibleStudents(jobDriveId, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success(students));
    }
    
    @GetMapping("/job/{jobDriveId}/ineligible-students")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Get ineligible students with reasons")
    public ResponseEntity<ApiResponse<List<IneligibleStudent>>> getIneligibleStudents(
            @PathVariable Long jobDriveId,
            @CurrentUser User user) {
        
        List<IneligibleStudent> students = eligibilityService.getIneligibleStudents(jobDriveId, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success(students));
    }
}
