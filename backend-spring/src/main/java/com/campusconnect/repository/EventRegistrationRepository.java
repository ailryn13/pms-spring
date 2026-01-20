package com.campusconnect.repository;

import com.campusconnect.model.EventRegistration;
import com.campusconnect.model.EventRegistration.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventRegistrationRepository extends JpaRepository<EventRegistration, Long> {
    
    // Find by event and student
    Optional<EventRegistration> findByEventIdAndStudentId(Long eventId, Long studentId);
    
    // Check if student registered
    boolean existsByEventIdAndStudentId(Long eventId, Long studentId);
    
    // Find all registrations for event
    List<EventRegistration> findByEventIdOrderByRegisteredAtAsc(Long eventId);
    
    // Find registrations by status
    List<EventRegistration> findByEventIdAndStatus(Long eventId, RegistrationStatus status);
    
    // Find student's registrations
    List<EventRegistration> findByStudentIdOrderByRegisteredAtDesc(Long studentId);
    
    // Count registrations for event
    long countByEventId(Long eventId);
    
    long countByEventIdAndStatus(Long eventId, RegistrationStatus status);
    
    // Statistics
    @Query("SELECT er.status, COUNT(er) FROM EventRegistration er WHERE er.eventId = :eventId GROUP BY er.status")
    List<Object[]> getRegistrationStatsByEvent(@Param("eventId") Long eventId);
    
    // Delete all registrations for event
    void deleteByEventId(Long eventId);
}
