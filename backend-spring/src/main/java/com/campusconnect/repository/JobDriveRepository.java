package com.campusconnect.repository;

import com.campusconnect.model.JobDrive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobDriveRepository extends JpaRepository<JobDrive, Long> {
    
    // Multi-tenant queries
    Optional<JobDrive> findByIdAndCollegeId(Long id, String collegeId);
    
    Page<JobDrive> findByCollegeId(String collegeId, Pageable pageable);
    
    // List version without pagination for exports
    List<JobDrive> findByCollegeId(String collegeId);
    
    Page<JobDrive> findByCollegeIdAndStatus(String collegeId, JobDrive.JobStatus status, Pageable pageable);
    
    @Query("SELECT j FROM JobDrive j WHERE j.collegeId = :collegeId AND j.status = 'OPEN' " +
           "AND (:cgpa IS NULL OR j.criteriaCgpa IS NULL OR j.criteriaCgpa <= :cgpa) " +
           "AND (:tenth IS NULL OR j.criteria10th IS NULL OR j.criteria10th <= :tenth) " +
           "AND (:twelfth IS NULL OR j.criteria12th IS NULL OR j.criteria12th <= :twelfth) " +
           "AND (:backlogs IS NULL OR j.maxActiveBacklogs IS NULL OR j.maxActiveBacklogs >= :backlogs)")
    Page<JobDrive> findEligibleJobs(
        @Param("collegeId") String collegeId,
        @Param("cgpa") BigDecimal cgpa,
        @Param("tenth") BigDecimal tenth,
        @Param("twelfth") BigDecimal twelfth,
        @Param("backlogs") Integer backlogs,
        Pageable pageable
    );
    
    @Query("SELECT COUNT(j) FROM JobDrive j WHERE j.collegeId = :collegeId AND j.status = :status")
    long countByCollegeIdAndStatus(@Param("collegeId") String collegeId, @Param("status") JobDrive.JobStatus status);
    
    long countByCollegeId(String collegeId);
}
