package com.campusconnect.repository;

import com.campusconnect.model.Application;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    
    // Multi-tenant queries
    Optional<Application> findByIdAndCollegeId(Long id, String collegeId);
    
    Page<Application> findByStudentIdAndCollegeId(Long studentId, String collegeId, Pageable pageable);
    
    Page<Application> findByJobDriveIdAndCollegeId(Long jobDriveId, String collegeId, Pageable pageable);
    
    // List versions for exports
    List<Application> findByCollegeId(String collegeId);
    
    List<Application> findByJobDriveId(Long jobDriveId);
    
    boolean existsByStudentIdAndJobDriveIdAndCollegeId(Long studentId, Long jobDriveId, String collegeId);
    
    Optional<Application> findByStudentIdAndJobDriveIdAndCollegeId(Long studentId, Long jobDriveId, String collegeId);
    
    @Query("SELECT COUNT(a) FROM Application a WHERE a.collegeId = :collegeId AND a.jobDrive.id = :jobId")
    long countByJobDriveId(@Param("collegeId") String collegeId, @Param("jobId") Long jobId);
    
    @Query("SELECT COUNT(a) FROM Application a WHERE a.collegeId = :collegeId AND a.status = :status")
    long countByCollegeIdAndStatus(@Param("collegeId") String collegeId, @Param("status") Application.ApplicationStatus status);
    
    long countByCollegeId(String collegeId);
    
    long countByStudentIdAndCollegeId(Long studentId, String collegeId);
    
    java.util.List<Application> findTop5ByStudentIdOrderByAppliedAtDesc(Long studentId);
}
