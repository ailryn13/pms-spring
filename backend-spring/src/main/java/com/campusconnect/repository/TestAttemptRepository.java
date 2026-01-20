package com.campusconnect.repository;

import com.campusconnect.model.TestAttempt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TestAttemptRepository extends JpaRepository<TestAttempt, Long> {
    
    Optional<TestAttempt> findByIdAndCollegeId(Long id, String collegeId);
    
    Optional<TestAttempt> findByStudentIdAndTestIdAndCollegeId(Long studentId, Long testId, String collegeId);
    
    Page<TestAttempt> findByStudentIdAndCollegeId(Long studentId, String collegeId, Pageable pageable);
    
    Page<TestAttempt> findByTestIdAndCollegeId(Long testId, String collegeId, Pageable pageable);
    
    boolean existsByStudentIdAndTestIdAndCollegeId(Long studentId, Long testId, String collegeId);
}
