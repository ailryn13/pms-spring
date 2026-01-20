package com.campusconnect.service;

import com.campusconnect.dto.response.DashboardStatsResponse;
import com.campusconnect.model.Application;
import com.campusconnect.model.JobDrive;
import com.campusconnect.repository.ApplicationRepository;
import com.campusconnect.repository.JobDriveRepository;
import com.campusconnect.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Dashboard Statistics Service - Real-time analytics.
 * 
 * As per PRD Section 4: Dashboard for Admin, Moderator, Student.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {
    
    private final StudentRepository studentRepository;
    private final JobDriveRepository jobDriveRepository;
    private final ApplicationRepository applicationRepository;
    
    /**
     * Get admin dashboard statistics.
     */
    public DashboardStatsResponse getAdminDashboard(String collegeId) {
        long totalStudents = studentRepository.countByCollegeId(collegeId);
        long verifiedStudents = studentRepository.countByCollegeIdAndIsVerifiedTrue(collegeId);
        long placedStudents = studentRepository.countByCollegeIdAndIsPlacedTrue(collegeId);
        
        long totalJobs = jobDriveRepository.countByCollegeId(collegeId);
        long openJobs = jobDriveRepository.countByCollegeIdAndStatus(collegeId, JobDrive.JobStatus.OPEN);
        
        long totalApplications = applicationRepository.countByCollegeId(collegeId);
        
        // Placement rate
        double placementRate = totalStudents > 0 
            ? (double) placedStudents / verifiedStudents * 100 
            : 0;
        
        // Applications by status
        Map<String, Long> applicationsByStatus = Map.of(
            "applied", applicationRepository.countByCollegeIdAndStatus(collegeId, Application.ApplicationStatus.APPLIED),
            "shortlisted", applicationRepository.countByCollegeIdAndStatus(collegeId, Application.ApplicationStatus.SHORTLISTED),
            "interviewed", applicationRepository.countByCollegeIdAndStatus(collegeId, Application.ApplicationStatus.INTERVIEWED),
            "selected", applicationRepository.countByCollegeIdAndStatus(collegeId, Application.ApplicationStatus.SELECTED),
            "placed", applicationRepository.countByCollegeIdAndStatus(collegeId, Application.ApplicationStatus.PLACED),
            "rejected", applicationRepository.countByCollegeIdAndStatus(collegeId, Application.ApplicationStatus.REJECTED)
        );
        
        return DashboardStatsResponse.builder()
            .totalStudents(totalStudents)
            .verifiedStudents(verifiedStudents)
            .unverifiedStudents(totalStudents - verifiedStudents)
            .placedStudents(placedStudents)
            .totalJobDrives(totalJobs)
            .openJobDrives(openJobs)
            .closedJobDrives(totalJobs - openJobs)
            .totalApplications(totalApplications)
            .placementRate(Math.round(placementRate * 100.0) / 100.0)
            .applicationsByStatus(applicationsByStatus)
            .build();
    }
    
    /**
     * Get moderator dashboard statistics.
     * Focused on pending verifications and recent activity.
     */
    public DashboardStatsResponse getModeratorDashboard(String collegeId) {
        long totalStudents = studentRepository.countByCollegeId(collegeId);
        long verifiedStudents = studentRepository.countByCollegeIdAndIsVerifiedTrue(collegeId);
        long pendingVerifications = studentRepository.countByCollegeIdAndIsVerifiedFalse(collegeId);
        
        long openJobs = jobDriveRepository.countByCollegeIdAndStatus(collegeId, JobDrive.JobStatus.OPEN);
        
        return DashboardStatsResponse.builder()
            .totalStudents(totalStudents)
            .verifiedStudents(verifiedStudents)
            .unverifiedStudents(pendingVerifications)
            .openJobDrives(openJobs)
            .build();
    }
    
    /**
     * Get student dashboard statistics.
     */
    public DashboardStatsResponse getStudentDashboard(Long studentId, String collegeId) {
        long openJobs = jobDriveRepository.countByCollegeIdAndStatus(collegeId, JobDrive.JobStatus.OPEN);
        long myApplications = applicationRepository.countByStudentIdAndCollegeId(studentId, collegeId);
        
        // Get latest application statuses
        List<Application> recentApplications = applicationRepository.findTop5ByStudentIdOrderByAppliedAtDesc(studentId);
        Map<String, Long> myApplicationsByStatus = recentApplications.stream()
            .collect(Collectors.groupingBy(
                app -> app.getStatus().name(),
                Collectors.counting()
            ));
        
        return DashboardStatsResponse.builder()
            .openJobDrives(openJobs)
            .totalApplications(myApplications)
            .applicationsByStatus(myApplicationsByStatus)
            .build();
    }
}
