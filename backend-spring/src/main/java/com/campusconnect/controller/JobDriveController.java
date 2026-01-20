package com.campusconnect.controller;

import com.campusconnect.dto.request.ApplyJobRequest;
import com.campusconnect.dto.request.CreateJobDriveRequest;
import com.campusconnect.dto.response.ApiResponse;
import com.campusconnect.dto.response.ApplicationResponse;
import com.campusconnect.dto.response.JobDriveResponse;
import com.campusconnect.dto.response.PagedResponse;
import com.campusconnect.model.JobDrive;
import com.campusconnect.service.ApplicationService;
import com.campusconnect.service.JobDriveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Job Drive Controller - Job listings and applications.
 */
@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Job Drives", description = "Placement drive management and applications")
public class JobDriveController {
    
    private final JobDriveService jobDriveService;
    private final ApplicationService applicationService;
    
    @GetMapping
    @Operation(summary = "List open jobs", description = "Get all open job drives")
    public ResponseEntity<ApiResponse<PagedResponse<JobDriveResponse>>> getOpenJobs(
            @RequestAttribute("collegeId") String collegeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<JobDriveResponse> jobs = jobDriveService.getOpenJobs(
            collegeId, 
            PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        
        return ResponseEntity.ok(ApiResponse.success(toPagedResponse(jobs)));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get job details", description = "Get specific job drive details")
    public ResponseEntity<ApiResponse<JobDriveResponse>> getJob(
            @PathVariable Long id,
            @RequestAttribute("collegeId") String collegeId) {
        JobDriveResponse response = jobDriveService.getJobDrive(id, collegeId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Create job drive", description = "Create a new placement drive (Admin only)")
    public ResponseEntity<ApiResponse<JobDriveResponse>> createJob(
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("collegeId") String collegeId,
            @Valid @RequestBody CreateJobDriveRequest request) {
        
        JobDriveResponse response = jobDriveService.createJobDrive(request, userId, collegeId);
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("Job drive created successfully", response));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Update job drive", description = "Update an existing placement drive (Admin only)")
    public ResponseEntity<ApiResponse<JobDriveResponse>> updateJob(
            @PathVariable Long id,
            @RequestAttribute("collegeId") String collegeId,
            @Valid @RequestBody CreateJobDriveRequest request) {
        
        JobDriveResponse response = jobDriveService.updateJobDrive(id, request, collegeId);
        return ResponseEntity.ok(ApiResponse.success("Job drive updated successfully", response));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Delete job drive", description = "Delete a placement drive (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteJob(
            @PathVariable Long id,
            @RequestAttribute("collegeId") String collegeId) {
        
        jobDriveService.deleteJobDrive(id, collegeId);
        return ResponseEntity.ok(ApiResponse.success("Job drive deleted successfully", null));
    }
    
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Update job status", description = "Change job drive status (Admin only)")
    public ResponseEntity<ApiResponse<JobDriveResponse>> updateJobStatus(
            @PathVariable Long id,
            @RequestAttribute("collegeId") String collegeId,
            @RequestParam JobDrive.JobStatus status) {
        
        JobDriveResponse response = jobDriveService.updateJobStatus(id, status, collegeId);
        return ResponseEntity.ok(ApiResponse.success("Job status updated", response));
    }
    
    /**
     * ONE-CLICK APPLY - As per PRD Section 4, Module A
     */
    @PostMapping("/{id}/apply")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Apply for job", description = "One-click apply for a job drive (Student only)")
    public ResponseEntity<ApiResponse<ApplicationResponse>> applyForJob(
            @PathVariable Long id,
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("collegeId") String collegeId,
            @RequestBody(required = false) ApplyJobRequest request) {
        
        ApplicationResponse response = applicationService.applyForJob(
            userId, 
            id, 
            request != null ? request : new ApplyJobRequest(), 
            collegeId
        );
        
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("Application submitted successfully", response));
    }
    
    @GetMapping("/{id}/applications")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR', 'SUPER_ADMIN')")
    @Operation(summary = "Get job applications", description = "Get all applications for a job drive (Admin/Moderator only)")
    public ResponseEntity<ApiResponse<PagedResponse<ApplicationResponse>>> getJobApplications(
            @PathVariable Long id,
            @RequestAttribute("collegeId") String collegeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Page<ApplicationResponse> applications = applicationService.getJobApplications(
            id, 
            collegeId, 
            PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "appliedAt"))
        );
        
        return ResponseEntity.ok(ApiResponse.success(toPagedResponse(applications)));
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
