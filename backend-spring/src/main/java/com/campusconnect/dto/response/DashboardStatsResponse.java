package com.campusconnect.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * Dashboard Statistics Response DTO.
 */
@Data
@Builder
public class DashboardStatsResponse {
    
    // Student stats
    private Long totalStudents;
    private Long verifiedStudents;
    private Long unverifiedStudents;
    private Long placedStudents;
    
    // Job drive stats
    private Long totalJobDrives;
    private Long openJobDrives;
    private Long closedJobDrives;
    
    // Application stats
    private Long totalApplications;
    private Double placementRate;
    private Map<String, Long> applicationsByStatus;
}
