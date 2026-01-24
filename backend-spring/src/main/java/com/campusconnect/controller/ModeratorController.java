package com.campusconnect.controller;

import com.campusconnect.dto.request.VerifyStudentRequest;
import com.campusconnect.dto.response.ApiResponse;
import com.campusconnect.dto.response.DashboardStatsResponse;
import com.campusconnect.dto.response.PagedResponse;
import com.campusconnect.dto.response.StudentResponse;
import com.campusconnect.dto.response.ApplicationResponse;
import com.campusconnect.dto.response.JobDriveResponse;
import com.campusconnect.service.DashboardService;
import com.campusconnect.service.StudentService;
import com.campusconnect.service.JobDriveService;
import com.campusconnect.service.ApplicationService;
import com.campusconnect.repository.UserRepository;
import com.campusconnect.model.User;
import com.campusconnect.exception.NotFoundException;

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
import java.util.Map;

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
    private final JobDriveService jobDriveService;
    private final ApplicationService applicationService;
    private final com.campusconnect.service.AuthService authService;
    private final UserRepository userRepository;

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

    @GetMapping("/jobs")
    @Operation(summary = "Get jobs", description = "Get job drives for the moderator's college")
    public ResponseEntity<ApiResponse<PagedResponse<JobDriveResponse>>> getJobs(
            @RequestAttribute("collegeId") String collegeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<JobDriveResponse> jobs = jobDriveService.getAllJobs(collegeId, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(toPagedResponse(jobs)));
    }

    @GetMapping("/students")
    @Operation(summary = "Get all students", description = "Get all students for the current college")
    public ResponseEntity<ApiResponse<PagedResponse<StudentResponse>>> getStudents(
            @RequestAttribute("collegeId") String collegeId,
            @RequestParam(required = false) String department,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {

        // This is a simplified version, ideally StudentService should have a filtered
        // method
        // For now, we reuse search or implement a new method in StudentService
        // Let's assume studentService has getStudentsByCollege
        Page<StudentResponse> students = studentService.getStudentsByCollege(collegeId, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(toPagedResponse(students)));
    }

    @GetMapping("/applications")
    @Operation(summary = "Get applications", description = "Get all applications for the current college")
    public ResponseEntity<ApiResponse<PagedResponse<ApplicationResponse>>> getApplications(
            @RequestAttribute("collegeId") String collegeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<ApplicationResponse> applications = applicationService.getCollegeApplications(collegeId,
                PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(toPagedResponse(applications)));
    }

    @GetMapping("/verification/queue/count")
    @Operation(summary = "Get queue count", description = "Get count of pending verifications")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getQueueCount(
            @RequestAttribute("collegeId") String collegeId) {
        long count = dashboardService.getVerificationQueueCount(collegeId);
        return ResponseEntity.ok(ApiResponse.success(Map.of("count", count)));
    }

    @PostMapping("/students")
    @Operation(summary = "Create student", description = "Create a new student in moderator's department")
    public ResponseEntity<ApiResponse<com.campusconnect.dto.response.AuthResponse>> createStudent(
            @RequestAttribute("collegeId") String collegeId,
            @RequestAttribute("userId") Long moderatorId,
            @Valid @RequestBody com.campusconnect.dto.request.RegisterRequest request) {

        if (moderatorId == null) {
            throw new com.campusconnect.exception.BadRequestException("Moderator ID missing in request");
        }

        // Get moderator's department from the authenticated user
        User moderator = userRepository.findById(moderatorId.longValue())
                .orElseThrow(() -> new NotFoundException("Moderator not found"));
        String moderatorDepartment = moderator.getAssignedDepartment();

        // Override the department in the request with moderator's department
        // This ensures students are created in the moderator's department only
        com.campusconnect.dto.request.RegisterRequest studentRequest = com.campusconnect.dto.request.RegisterRequest
                .builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .fullName(request.getFullName())
                .password(request.getPassword())
                .collegeId(collegeId)
                .department(moderatorDepartment)
                .build();

        com.campusconnect.dto.response.AuthResponse response = authService.register(studentRequest);
        return ResponseEntity.ok(ApiResponse.success(response));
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
