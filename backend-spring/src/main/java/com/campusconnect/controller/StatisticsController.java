package com.campusconnect.controller;

import com.campusconnect.dto.response.ApiResponse;
import com.campusconnect.dto.response.PlacementStatisticsResponse;
import com.campusconnect.model.User;
import com.campusconnect.security.CurrentUser;
import com.campusconnect.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/statistics")
@RequiredArgsConstructor
@Tag(name = "Statistics", description = "Placement statistics and reports APIs")
public class StatisticsController {
    
    private final StatisticsService statisticsService;
    
    @GetMapping("/placement")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Get comprehensive placement statistics")
    public ResponseEntity<ApiResponse<PlacementStatisticsResponse>> getPlacementStatistics(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String branch,
            @CurrentUser User user) {
        
        PlacementStatisticsResponse stats = statisticsService
                .getPlacementStatistics(user.getCollegeId(), year, branch);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
    
    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Get dashboard quick stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardStats(
            @CurrentUser User user) {
        
        Map<String, Object> stats = statisticsService.getDashboardStats(user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
