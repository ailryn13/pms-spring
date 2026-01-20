package com.campusconnect.repository;

import com.campusconnect.model.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TestRepository extends JpaRepository<Test, Long> {
    
    Optional<Test> findByIdAndCollegeId(Long id, String collegeId);
    
    Page<Test> findByCollegeId(String collegeId, Pageable pageable);
    
    Page<Test> findByCollegeIdAndStatus(String collegeId, Test.TestStatus status, Pageable pageable);
    
    Page<Test> findByJobDriveIdAndCollegeId(Long jobDriveId, String collegeId, Pageable pageable);
}
