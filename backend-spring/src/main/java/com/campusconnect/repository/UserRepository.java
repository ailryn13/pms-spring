package com.campusconnect.repository;

import com.campusconnect.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByEmailAndCollegeId(String email, String collegeId);
    
    boolean existsByEmail(String email);
    
    Page<User> findByCollegeId(String collegeId, Pageable pageable);
    
    Page<User> findByCollegeIdAndRole(String collegeId, User.Role role, Pageable pageable);
    
    boolean existsByEmailAndCollegeId(String email, String collegeId);
    
    long countByRole(User.Role role);
    
    long countByCollegeId(String collegeId);
}
