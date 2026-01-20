package com.campusconnect.service;

import com.campusconnect.dto.response.AuditLogResponse;
import com.campusconnect.dto.response.PagedResponse;
import com.campusconnect.model.AuditLog;
import com.campusconnect.model.AuditLog.AuditStatus;
import com.campusconnect.model.User;
import com.campusconnect.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuditService {
    
    private final AuditLogRepository auditLogRepository;
    
    /**
     * Log an action (async for performance)
     */
    @Async
    public void logAction(String action, String entityType, Long entityId, 
                          String description, String oldValue, String newValue,
                          User user, HttpServletRequest request) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .collegeId(user != null ? user.getCollegeId() : null)
                    .userId(user != null ? user.getId() : null)
                    .userEmail(user != null ? user.getEmail() : null)
                    .userRole(user != null ? user.getRole().name() : null)
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .description(description)
                    .oldValue(oldValue)
                    .newValue(newValue)
                    .ipAddress(getClientIp(request))
                    .userAgent(request != null ? request.getHeader("User-Agent") : null)
                    .requestMethod(request != null ? request.getMethod() : null)
                    .requestUrl(request != null ? request.getRequestURI() : null)
                    .status(AuditStatus.SUCCESS)
                    .build();
            
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to log audit action: {}", action, e);
        }
    }
    
    /**
     * Log a failed action
     */
    @Async
    public void logFailedAction(String action, String entityType, Long entityId,
                                 String description, String errorMessage,
                                 User user, HttpServletRequest request) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .collegeId(user != null ? user.getCollegeId() : null)
                    .userId(user != null ? user.getId() : null)
                    .userEmail(user != null ? user.getEmail() : null)
                    .userRole(user != null ? user.getRole().name() : null)
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .description(description)
                    .ipAddress(getClientIp(request))
                    .userAgent(request != null ? request.getHeader("User-Agent") : null)
                    .requestMethod(request != null ? request.getMethod() : null)
                    .requestUrl(request != null ? request.getRequestURI() : null)
                    .status(AuditStatus.FAILURE)
                    .errorMessage(errorMessage)
                    .build();
            
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to log failed audit action: {}", action, e);
        }
    }
    
    /**
     * Log authentication events
     */
    @Async
    public void logAuthEvent(String action, String email, boolean success, 
                              String errorMessage, HttpServletRequest request) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .action(action)
                    .entityType("AUTH")
                    .userEmail(email)
                    .description(success ? "Authentication successful" : "Authentication failed")
                    .ipAddress(getClientIp(request))
                    .userAgent(request != null ? request.getHeader("User-Agent") : null)
                    .requestMethod(request != null ? request.getMethod() : null)
                    .requestUrl(request != null ? request.getRequestURI() : null)
                    .status(success ? AuditStatus.SUCCESS : AuditStatus.FAILURE)
                    .errorMessage(errorMessage)
                    .build();
            
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to log auth event: {}", action, e);
        }
    }
    
    /**
     * Simplified log action for system operations (without HttpServletRequest)
     */
    @Async
    public void logSystemAction(String action, String entityType, String entityId,
                                String collegeId, String userRole, String description) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .collegeId(collegeId)
                    .userRole(userRole)
                    .action(action)
                    .entityType(entityType)
                    .description(description)
                    .status(AuditStatus.SUCCESS)
                    .build();
            
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to log system action: {}", action, e);
        }
    }
    
    /**
     * Get audit logs for a college
     */
    @Transactional(readOnly = true)
    public PagedResponse<AuditLogResponse> getAuditLogs(String collegeId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<AuditLog> logsPage = auditLogRepository.findByCollegeId(collegeId, pageable);
        
        List<AuditLogResponse> logs = logsPage.getContent().stream()
                .map(AuditLogResponse::fromEntity)
                .collect(Collectors.toList());
        
        return PagedResponse.<AuditLogResponse>builder()
                .content(logs)
                .page(page)
                .size(size)
                .totalElements(logsPage.getTotalElements())
                .totalPages(logsPage.getTotalPages())
                .last(logsPage.isLast())
                .build();
    }
    
    /**
     * Get audit logs by user
     */
    @Transactional(readOnly = true)
    public PagedResponse<AuditLogResponse> getAuditLogsByUser(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<AuditLog> logsPage = auditLogRepository.findByUserId(userId, pageable);
        
        List<AuditLogResponse> logs = logsPage.getContent().stream()
                .map(AuditLogResponse::fromEntity)
                .collect(Collectors.toList());
        
        return PagedResponse.<AuditLogResponse>builder()
                .content(logs)
                .page(page)
                .size(size)
                .totalElements(logsPage.getTotalElements())
                .totalPages(logsPage.getTotalPages())
                .last(logsPage.isLast())
                .build();
    }
    
    /**
     * Get audit logs by date range
     */
    @Transactional(readOnly = true)
    public PagedResponse<AuditLogResponse> getAuditLogsByDateRange(
            String collegeId, LocalDateTime start, LocalDateTime end, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<AuditLog> logsPage = auditLogRepository.findByDateRange(collegeId, start, end, pageable);
        
        List<AuditLogResponse> logs = logsPage.getContent().stream()
                .map(AuditLogResponse::fromEntity)
                .collect(Collectors.toList());
        
        return PagedResponse.<AuditLogResponse>builder()
                .content(logs)
                .page(page)
                .size(size)
                .totalElements(logsPage.getTotalElements())
                .totalPages(logsPage.getTotalPages())
                .last(logsPage.isLast())
                .build();
    }
    
    /**
     * Search audit logs
     */
    @Transactional(readOnly = true)
    public PagedResponse<AuditLogResponse> searchAuditLogs(
            String collegeId, String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<AuditLog> logsPage = auditLogRepository.searchAuditLogs(collegeId, search, pageable);
        
        List<AuditLogResponse> logs = logsPage.getContent().stream()
                .map(AuditLogResponse::fromEntity)
                .collect(Collectors.toList());
        
        return PagedResponse.<AuditLogResponse>builder()
                .content(logs)
                .page(page)
                .size(size)
                .totalElements(logsPage.getTotalElements())
                .totalPages(logsPage.getTotalPages())
                .last(logsPage.isLast())
                .build();
    }
    
    /**
     * Get audit logs for entity
     */
    @Transactional(readOnly = true)
    public List<AuditLogResponse> getAuditLogsForEntity(String entityType, Long entityId) {
        return auditLogRepository.findByEntityTypeAndEntityIdOrderByCreatedAtDesc(entityType, entityId)
                .stream()
                .map(AuditLogResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get recent logs
     */
    @Transactional(readOnly = true)
    public List<AuditLogResponse> getRecentLogs(String collegeId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return auditLogRepository.findRecentLogs(collegeId, pageable).stream()
                .map(AuditLogResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Delete old logs
     */
    public int deleteOldLogs(int daysOld) {
        LocalDateTime before = LocalDateTime.now().minusDays(daysOld);
        int count = auditLogRepository.deleteOldLogs(before);
        if (count > 0) {
            log.info("Deleted {} old audit logs", count);
        }
        return count;
    }
    
    // Helper to get client IP
    private String getClientIp(HttpServletRequest request) {
        if (request == null) return null;
        
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        // Handle multiple IPs (from proxy chain)
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        return ip;
    }
}
