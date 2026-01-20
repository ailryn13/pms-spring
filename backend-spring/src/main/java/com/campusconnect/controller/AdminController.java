package com.campusconnect.controller;

import com.campusconnect.dto.response.ApiResponse;
import com.campusconnect.dto.response.DashboardStatsResponse;
import com.campusconnect.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Admin Controller - Administrative functions.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Admin", description = "Administrative endpoints")
public class AdminController {
    
    private final DashboardService dashboardService;
    
    @GetMapping("/dashboard")
    @Operation(summary = "Get dashboard", description = "Get admin dashboard with comprehensive statistics")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboard(
            @RequestAttribute("collegeId") String collegeId) {
        DashboardStatsResponse response = dashboardService.getAdminDashboard(collegeId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
