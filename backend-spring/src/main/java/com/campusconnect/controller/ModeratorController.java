package com.campusconnect.controller;

import com.campusconnect.dto.request.VerifyStudentRequest;
import com.campusconnect.dto.response.ApiResponse;
import com.campusconnect.dto.response.DashboardStatsResponse;
import com.campusconnect.dto.response.PagedResponse;
import com.campusconnect.dto.response.StudentResponse;
import com.campusconnect.service.DashboardService;
import com.campusconnect.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Moderator Controller - Student verification workflow.
 * 
 * As per PRD Section 4: Moderator approves/rejects student profiles.
 */
@RestController
@RequestMapping("/api/moderator")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN', 'SUPER_ADMIN')")
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Moderator", description = "Student verification and moderation endpoints")
public class ModeratorController {

    private final StudentService studentService;
    private final DashboardService dashboardService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get dashboard", description = "Get moderator dashboard statistics")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboard(
            @RequestAttribute("collegeId") String collegeId) {
        DashboardStatsResponse response = dashboardService.getModeratorDashboard(collegeId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/pending-verifications")
    @Operation(summary = "Get pending verifications", description = "List students pending profile verification")
    public ResponseEntity<ApiResponse<PagedResponse<StudentResponse>>> getPendingVerifications(
            @RequestAttribute("collegeId") String collegeId,
            @RequestParam(required = false) String branch,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<StudentResponse> students;
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt"));

        if (branch != null && !branch.isEmpty()) {
            students = studentService.getPendingVerificationsByBranch(collegeId, branch, pageRequest);
        } else {
            students = studentService.getPendingVerifications(collegeId, pageRequest);
        }

        return ResponseEntity.ok(ApiResponse.success(toPagedResponse(students)));
    }

    @GetMapping("/students/{id}")
    @Operation(summary = "Get student details", description = "Get detailed student profile for verification")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudent(
            @PathVariable Long id,
            @RequestAttribute("collegeId") String collegeId) {
        StudentResponse response = studentService.getStudent(id, collegeId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * VERIFY STUDENT - As per PRD Section 4, Module A
     * 
     * Endpoint: POST /api/moderator/verify/{studentId}
     */
    @PostMapping("/verify/{studentId}")
    @Operation(summary = "Verify student", description = "Approve or reject student profile verification")
    public ResponseEntity<ApiResponse<StudentResponse>> verifyStudent(
            @PathVariable Long studentId,
            @RequestAttribute("userId") Long moderatorId,
            @RequestAttribute("collegeId") String collegeId,
            @Valid @RequestBody VerifyStudentRequest request) {

        StudentResponse response = studentService.verifyStudent(
                studentId,
                moderatorId,
                request.getApproved(),
                request.getNotes(),
                collegeId);

        String message = request.getApproved()
                ? "Student profile verified successfully"
                : "Student profile verification rejected";

        return ResponseEntity.ok(ApiResponse.success(message, response));
    }

    /**
     * REJECT STUDENT - As per PRD Section 8
     * 
     * Endpoint: POST /api/moderator/reject/{studentId}
     * Explicit rejection endpoint for API clarity as specified in PRD.
     */
    @PostMapping("/reject/{studentId}")
    @Operation(summary = "Reject student", description = "Reject student profile verification with reason")
    public ResponseEntity<ApiResponse<StudentResponse>> rejectStudent(
            @PathVariable Long studentId,
            @RequestAttribute("userId") Long moderatorId,
            @RequestAttribute("collegeId") String collegeId,
            @Valid @RequestBody VerifyStudentRequest request) {

        StudentResponse response = studentService.verifyStudent(
                studentId,
                moderatorId,
                false, // Always reject
                request.getNotes(),
                collegeId);

        return ResponseEntity.ok(ApiResponse.success("Student profile verification rejected", response));
    }

    @GetMapping("/search")
    @Operation(summary = "Search students", description = "Search students by name, email, or roll number")
    public ResponseEntity<ApiResponse<PagedResponse<StudentResponse>>> searchStudents(
            @RequestAttribute("collegeId") String collegeId,
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "fullName"));
        Page<StudentResponse> students = studentService.searchStudents(collegeId, query, pageRequest);

        return ResponseEntity.ok(ApiResponse.success(toPagedResponse(students)));
    }

    private <T> PagedResponse<T> toPagedResponse(Page<T> page) {
        return PagedResponse.<T>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .empty(page.isEmpty())
                .build();
    }
}
