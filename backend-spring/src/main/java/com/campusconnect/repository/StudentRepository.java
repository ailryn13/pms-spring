package com.campusconnect.repository;

import com.campusconnect.model.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    
    // Multi-tenant queries - Always filter by collegeId
    Optional<Student> findByIdAndCollegeId(Long id, String collegeId);
    
    Optional<Student> findByEmailAndCollegeId(String email, String collegeId);
    
    Optional<Student> findByEmail(String email);
    
    boolean existsByEmailAndCollegeId(String email, String collegeId);
    
    Page<Student> findByCollegeId(String collegeId, Pageable pageable);
    
    List<Student> findByCollegeId(String collegeId);
    
    List<Student> findByCollegeIdAndIsVerifiedTrue(String collegeId);
    
    @Query("SELECT s FROM Student s WHERE s.collegeId = :collegeId AND s.verificationStatus = :status")
    Page<Student> findByCollegeIdAndVerificationStatus(
        @Param("collegeId") String collegeId,
        @Param("status") Student.VerificationStatus status,
        Pageable pageable
    );
    
    @Query("SELECT s FROM Student s WHERE s.collegeId = :collegeId AND s.branch = :branch AND s.verificationStatus = :status")
    Page<Student> findByCollegeIdAndBranchAndVerificationStatus(
        @Param("collegeId") String collegeId,
        @Param("branch") String branch,
        @Param("status") Student.VerificationStatus status,
        Pageable pageable
    );
    
    @Query("SELECT COUNT(s) FROM Student s WHERE s.collegeId = :collegeId")
    long countByCollegeId(@Param("collegeId") String collegeId);
    
    @Query("SELECT COUNT(s) FROM Student s WHERE s.collegeId = :collegeId AND s.isPlaced = true")
    long countPlacedByCollegeId(@Param("collegeId") String collegeId);
    
    @Query("SELECT COUNT(s) FROM Student s WHERE s.collegeId = :collegeId AND s.isVerified = true")
    long countVerifiedByCollegeId(@Param("collegeId") String collegeId);
    
    long countByCollegeIdAndIsVerifiedTrue(String collegeId);
    
    long countByCollegeIdAndIsVerifiedFalse(String collegeId);
    
    long countByCollegeIdAndIsPlacedTrue(String collegeId);
    
    // Search methods - search by name, email, or branch
    @Query("SELECT s FROM Student s WHERE s.collegeId = :collegeId AND " +
           "(LOWER(s.fullName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(s.email) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(s.branch) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Student> searchByCollegeId(
        @Param("collegeId") String collegeId,
        @Param("query") String query,
        Pageable pageable
    );
}
