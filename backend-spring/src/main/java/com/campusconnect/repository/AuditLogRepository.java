package com.campusconnect.repository;

import com.campusconnect.model.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    
    // Find by college
    Page<AuditLog> findByCollegeId(String collegeId, Pageable pageable);
    
    // Find by user
    Page<AuditLog> findByUserId(Long userId, Pageable pageable);
    
    List<AuditLog> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    // Find by action
    List<AuditLog> findByCollegeIdAndAction(String collegeId, String action);
    
    // Find by entity type
    List<AuditLog> findByCollegeIdAndEntityType(String collegeId, String entityType);
    
    // Find by entity
    List<AuditLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(String entityType, Long entityId);
    
    // Find by date range
    @Query("SELECT a FROM AuditLog a WHERE a.collegeId = :collegeId " +
           "AND a.createdAt BETWEEN :start AND :end ORDER BY a.createdAt DESC")
    Page<AuditLog> findByDateRange(@Param("collegeId") String collegeId,
                                    @Param("start") LocalDateTime start,
                                    @Param("end") LocalDateTime end,
                                    Pageable pageable);
    
    // Find recent logs
    @Query("SELECT a FROM AuditLog a WHERE a.collegeId = :collegeId ORDER BY a.createdAt DESC")
    List<AuditLog> findRecentLogs(@Param("collegeId") String collegeId, Pageable pageable);
    
    // Find failed actions
    @Query("SELECT a FROM AuditLog a WHERE a.collegeId = :collegeId AND a.status = 'FAILURE' " +
           "ORDER BY a.createdAt DESC")
    List<AuditLog> findFailedActions(@Param("collegeId") String collegeId);
    
    // Search audit logs
    @Query("SELECT a FROM AuditLog a WHERE a.collegeId = :collegeId " +
           "AND (LOWER(a.action) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(a.description) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(a.userEmail) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<AuditLog> searchAuditLogs(@Param("collegeId") String collegeId,
                                    @Param("search") String search,
                                    Pageable pageable);
    
    // Statistics
    long countByCollegeId(String collegeId);
    
    @Query("SELECT a.action, COUNT(a) FROM AuditLog a WHERE a.collegeId = :collegeId GROUP BY a.action")
    List<Object[]> getActionStatistics(@Param("collegeId") String collegeId);
    
    // Delete old logs
    @Modifying
    @Query("DELETE FROM AuditLog a WHERE a.createdAt < :before")
    int deleteOldLogs(@Param("before") LocalDateTime before);
}
