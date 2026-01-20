package com.campusconnect.controller;

import com.campusconnect.dto.response.ApiResponse;
import com.campusconnect.dto.response.AuditLogResponse;
import com.campusconnect.dto.response.PagedResponse;
import com.campusconnect.model.User;
import com.campusconnect.security.CurrentUser;
import com.campusconnect.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/audit")
@RequiredArgsConstructor
@Tag(name = "Audit", description = "Audit log APIs")
@PreAuthorize("hasRole('ADMIN')")
public class AuditController {
    
    private final AuditService auditService;
    
    @GetMapping
    @Operation(summary = "Get audit logs with pagination")
    public ResponseEntity<ApiResponse<PagedResponse<AuditLogResponse>>> getAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @CurrentUser User user) {
        
        PagedResponse<AuditLogResponse> logs = auditService.getAuditLogs(user.getCollegeId(), page, size);
        return ResponseEntity.ok(ApiResponse.success(logs));
    }
    
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get audit logs for a specific user")
    public ResponseEntity<ApiResponse<PagedResponse<AuditLogResponse>>> getAuditLogsByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        PagedResponse<AuditLogResponse> logs = auditService.getAuditLogsByUser(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(logs));
    }
    
    @GetMapping("/date-range")
    @Operation(summary = "Get audit logs by date range")
    public ResponseEntity<ApiResponse<PagedResponse<AuditLogResponse>>> getAuditLogsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @CurrentUser User user) {
        
        PagedResponse<AuditLogResponse> logs = auditService
                .getAuditLogsByDateRange(user.getCollegeId(), start, end, page, size);
        return ResponseEntity.ok(ApiResponse.success(logs));
    }
    
    @GetMapping("/entity/{entityType}/{entityId}")
    @Operation(summary = "Get audit logs for a specific entity")
    public ResponseEntity<ApiResponse<List<AuditLogResponse>>> getAuditLogsForEntity(
            @PathVariable String entityType,
            @PathVariable Long entityId) {
        
        List<AuditLogResponse> logs = auditService.getAuditLogsForEntity(entityType, entityId);
        return ResponseEntity.ok(ApiResponse.success(logs));
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search audit logs")
    public ResponseEntity<ApiResponse<PagedResponse<AuditLogResponse>>> searchAuditLogs(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @CurrentUser User user) {
        
        PagedResponse<AuditLogResponse> logs = auditService
                .searchAuditLogs(user.getCollegeId(), q, page, size);
        return ResponseEntity.ok(ApiResponse.success(logs));
    }
    
    @GetMapping("/recent")
    @Operation(summary = "Get recent audit logs")
    public ResponseEntity<ApiResponse<List<AuditLogResponse>>> getRecentLogs(
            @RequestParam(defaultValue = "50") int limit,
            @CurrentUser User user) {
        
        List<AuditLogResponse> logs = auditService.getRecentLogs(user.getCollegeId(), limit);
        return ResponseEntity.ok(ApiResponse.success(logs));
    }
}
