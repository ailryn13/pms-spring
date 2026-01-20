package com.campusconnect.repository;

import com.campusconnect.model.Invitation;
import com.campusconnect.model.Invitation.InvitationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvitationRepository extends JpaRepository<Invitation, Long> {
    
    // Find by token
    Optional<Invitation> findByToken(String token);
    
    // Find by email
    Optional<Invitation> findByEmail(String email);
    
    // Find pending invitation by email
    @Query("SELECT i FROM Invitation i WHERE i.email = :email " +
           "AND i.status = 'PENDING' AND i.expiresAt > :now")
    Optional<Invitation> findActivePendingInvitation(@Param("email") String email, 
                                                      @Param("now") LocalDateTime now);
    
    // Find by college
    Page<Invitation> findByCollegeId(String collegeId, Pageable pageable);
    
    List<Invitation> findByCollegeIdOrderByCreatedAtDesc(String collegeId);
    
    // Find by status
    List<Invitation> findByCollegeIdAndStatus(String collegeId, InvitationStatus status);
    
    Page<Invitation> findByCollegeIdAndStatus(String collegeId, InvitationStatus status, Pageable pageable);
    
    // Find expired invitations
    @Query("SELECT i FROM Invitation i WHERE i.status = 'PENDING' AND i.expiresAt < :now")
    List<Invitation> findExpiredInvitations(@Param("now") LocalDateTime now);
    
    // Update expired invitations
    @Modifying
    @Query("UPDATE Invitation i SET i.status = 'EXPIRED' " +
           "WHERE i.status = 'PENDING' AND i.expiresAt < :now")
    int markExpiredInvitations(@Param("now") LocalDateTime now);
    
    // Statistics
    long countByCollegeId(String collegeId);
    
    long countByCollegeIdAndStatus(String collegeId, InvitationStatus status);
    
    // Check if email has pending invitation
    boolean existsByEmailAndStatusAndExpiresAtAfter(String email, InvitationStatus status, LocalDateTime now);
    
    // Find by department
    List<Invitation> findByCollegeIdAndDepartment(String collegeId, String department);
    
    // Delete old invitations
    @Modifying
    @Query("DELETE FROM Invitation i WHERE i.status IN ('USED', 'EXPIRED', 'CANCELLED') " +
           "AND i.createdAt < :before")
    int deleteOldInvitations(@Param("before") LocalDateTime before);
}
