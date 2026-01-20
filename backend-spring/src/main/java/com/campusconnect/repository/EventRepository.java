package com.campusconnect.repository;

import com.campusconnect.model.Event;
import com.campusconnect.model.Event.EventStatus;
import com.campusconnect.model.Event.EventType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    
    // Find by college
    Page<Event> findByCollegeId(String collegeId, Pageable pageable);
    
    List<Event> findByCollegeIdOrderByStartDateAsc(String collegeId);
    
    // Find by status
    List<Event> findByCollegeIdAndStatus(String collegeId, EventStatus status);
    
    // Find by type
    List<Event> findByCollegeIdAndEventType(String collegeId, EventType eventType);
    
    // Find published events
    List<Event> findByCollegeIdAndIsPublishedTrueOrderByStartDateAsc(String collegeId);
    
    // Find upcoming events
    @Query("SELECT e FROM Event e WHERE e.collegeId = :collegeId " +
           "AND e.startDate >= :now AND e.status = 'SCHEDULED' AND e.isPublished = true " +
           "ORDER BY e.startDate ASC")
    List<Event> findUpcomingEvents(@Param("collegeId") String collegeId, 
                                    @Param("now") LocalDateTime now);
    
    @Query("SELECT e FROM Event e WHERE e.collegeId = :collegeId " +
           "AND e.startDate >= :now AND e.status = 'SCHEDULED' AND e.isPublished = true " +
           "ORDER BY e.startDate ASC")
    Page<Event> findUpcomingEvents(@Param("collegeId") String collegeId, 
                                    @Param("now") LocalDateTime now,
                                    Pageable pageable);
    
    // Find events in date range (for calendar)
    @Query("SELECT e FROM Event e WHERE e.collegeId = :collegeId " +
           "AND e.startDate >= :start AND e.endDate <= :end " +
           "ORDER BY e.startDate ASC")
    List<Event> findEventsInDateRange(@Param("collegeId") String collegeId,
                                       @Param("start") LocalDateTime start,
                                       @Param("end") LocalDateTime end);
    
    // Find today's events
    @Query("SELECT e FROM Event e WHERE e.collegeId = :collegeId " +
           "AND DATE(e.startDate) = DATE(:today)")
    List<Event> findTodaysEvents(@Param("collegeId") String collegeId, 
                                  @Param("today") LocalDateTime today);
    
    // Find events by related job
    List<Event> findByCollegeIdAndRelatedJobId(String collegeId, Long jobId);
    
    // Find events by related drive
    List<Event> findByCollegeIdAndRelatedDriveId(String collegeId, Long driveId);
    
    // Find events requiring registration
    List<Event> findByCollegeIdAndRegistrationRequiredTrueAndStartDateAfterOrderByStartDateAsc(
        String collegeId, LocalDateTime now);
    
    // Statistics
    long countByCollegeId(String collegeId);
    
    long countByCollegeIdAndStatus(String collegeId, EventStatus status);
    
    // Search events
    @Query("SELECT e FROM Event e WHERE e.collegeId = :collegeId " +
           "AND (LOWER(e.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(e.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Event> searchEvents(@Param("collegeId") String collegeId, 
                              @Param("search") String search);
    
    // Find events with registration deadline approaching
    @Query("SELECT e FROM Event e WHERE e.collegeId = :collegeId " +
           "AND e.registrationRequired = true " +
           "AND e.registrationDeadline BETWEEN :now AND :deadline")
    List<Event> findEventsWithUpcomingDeadline(@Param("collegeId") String collegeId,
                                                @Param("now") LocalDateTime now,
                                                @Param("deadline") LocalDateTime deadline);
}
