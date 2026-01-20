package com.campusconnect.controller;

import com.campusconnect.dto.request.StudentUpdateRequest;
import com.campusconnect.dto.response.ApiResponse;
import com.campusconnect.dto.response.ApplicationResponse;
import com.campusconnect.dto.response.DashboardStatsResponse;
import com.campusconnect.dto.response.PagedResponse;
import com.campusconnect.dto.response.StudentResponse;
import com.campusconnect.exception.BadRequestException;
import com.campusconnect.service.ApplicationService;
import com.campusconnect.service.DashboardService;
import com.campusconnect.service.S3StorageService;
import com.campusconnect.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

/**
 * Student Controller - Student-specific endpoints.
 */
@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('STUDENT')")
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Student", description = "Student profile and dashboard endpoints")
public class StudentController {

    private final StudentService studentService;
    private final DashboardService dashboardService;
    private final ApplicationService applicationService;
    private final Optional<S3StorageService> s3StorageService;

    @Autowired
    public StudentController(StudentService studentService,
            DashboardService dashboardService,
            ApplicationService applicationService,
            @Autowired(required = false) S3StorageService s3StorageService) {
        this.studentService = studentService;
        this.dashboardService = dashboardService;
        this.applicationService = applicationService;
        this.s3StorageService = Optional.ofNullable(s3StorageService);
    }

    @GetMapping("/profile")
    @Operation(summary = "Get profile", description = "Get current student's profile")
    public ResponseEntity<ApiResponse<StudentResponse>> getProfile(
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("collegeId") String collegeId) {
        StudentResponse response = studentService.getStudent(userId, collegeId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update profile", description = "Update current student's profile")
    public ResponseEntity<ApiResponse<StudentResponse>> updateProfile(
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("collegeId") String collegeId,
            @Valid @RequestBody StudentUpdateRequest request) {
        StudentResponse response = studentService.updateStudent(userId, request, collegeId);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", response));
    }

    @GetMapping("/applications")
    @Operation(summary = "Get my applications", description = "Get student's own job applications")
    public ResponseEntity<ApiResponse<PagedResponse<ApplicationResponse>>> getMyApplications(
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("collegeId") String collegeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<ApplicationResponse> applications = applicationService.getStudentApplications(
                userId, collegeId, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "appliedAt")));

        PagedResponse<ApplicationResponse> pagedResponse = PagedResponse.<ApplicationResponse>builder()
                .content(applications.getContent())
                .page(applications.getNumber())
                .size(applications.getSize())
                .totalElements(applications.getTotalElements())
                .totalPages(applications.getTotalPages())
                .first(applications.isFirst())
                .last(applications.isLast())
                .empty(applications.isEmpty())
                .build();

        return ResponseEntity.ok(ApiResponse.success(pagedResponse));
    }

    @PostMapping(value = "/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload resume", description = "Upload resume PDF")
    public ResponseEntity<ApiResponse<StudentResponse>> uploadResume(
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("collegeId") String collegeId,
            @RequestParam("file") MultipartFile file) throws IOException {

        S3StorageService storage = s3StorageService
                .orElseThrow(() -> new BadRequestException("File storage is not configured"));
        String resumeUrl = storage.uploadResume(file, collegeId, userId);
        StudentResponse response = studentService.updateResumeUrl(userId, resumeUrl, collegeId);

        return ResponseEntity.ok(ApiResponse.success("Resume uploaded successfully", response));
    }

    @PostMapping(value = "/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload photo", description = "Upload profile photo")
    public ResponseEntity<ApiResponse<String>> uploadPhoto(
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("collegeId") String collegeId,
            @RequestParam("file") MultipartFile file) throws IOException {

        S3StorageService storage = s3StorageService
                .orElseThrow(() -> new BadRequestException("File storage is not configured"));
        String photoUrl = storage.uploadProfilePhoto(file, collegeId, userId);
        return ResponseEntity.ok(ApiResponse.success("Photo uploaded successfully", photoUrl));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get dashboard", description = "Get student dashboard statistics")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboard(
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("collegeId") String collegeId) {
        DashboardStatsResponse response = dashboardService.getStudentDashboard(userId, collegeId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
