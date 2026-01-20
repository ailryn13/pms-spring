package com.campusconnect.service;

import com.campusconnect.dto.request.EventRequest;
import com.campusconnect.dto.response.EventResponse;
import com.campusconnect.dto.response.PagedResponse;
import com.campusconnect.exception.ResourceNotFoundException;
import com.campusconnect.model.Event;
import com.campusconnect.model.Event.EventStatus;
import com.campusconnect.model.EventRegistration;
import com.campusconnect.model.EventRegistration.RegistrationStatus;
import com.campusconnect.model.User;
import com.campusconnect.repository.EventRegistrationRepository;
import com.campusconnect.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EventService {
    
    private final EventRepository eventRepository;
    private final EventRegistrationRepository eventRegistrationRepository;
    
    /**
     * Create a new event
     */
    public EventResponse createEvent(EventRequest request, User user) {
        Event event = Event.builder()
                .collegeId(user.getCollegeId())
                .title(request.getTitle())
                .description(request.getDescription())
                .eventType(request.getEventType())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .isAllDay(request.getIsAllDay())
                .locationType(request.getLocationType())
                .venue(request.getVenue())
                .room(request.getRoom())
                .building(request.getBuilding())
                .onlineLink(request.getOnlineLink())
                .platform(request.getPlatform())
                .relatedJobId(request.getRelatedJobId())
                .relatedDriveId(request.getRelatedDriveId())
                .companyName(request.getCompanyName())
                .companyLogoUrl(request.getCompanyLogoUrl())
                .targetAudience(request.getTargetAudience())
                .targetBranches(request.getTargetBranches())
                .targetYears(request.getTargetYears())
                .minCgpa(request.getMinCgpa())
                .maxBacklogs(request.getMaxBacklogs())
                .capacity(request.getCapacity())
                .registrationRequired(request.getRegistrationRequired())
                .registrationDeadline(request.getRegistrationDeadline())
                .status(request.getStatus())
                .isPublished(request.getIsPublished())
                .color(request.getColor())
                .priority(request.getPriority())
                .notes(request.getNotes())
                .createdById(user.getId())
                .createdByName(user.getFullName())
                .build();
        
        event = eventRepository.save(event);
        log.info("Created event: {} by user: {}", event.getId(), user.getEmail());
        
        return EventResponse.fromEntity(event);
    }
    
    /**
     * Get all events for a college
     */
    @Transactional(readOnly = true)
    public List<EventResponse> getAllEvents(String collegeId) {
        return eventRepository.findByCollegeIdOrderByStartDateAsc(collegeId).stream()
                .map(EventResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get events with pagination
     */
    @Transactional(readOnly = true)
    public PagedResponse<EventResponse> getEventsPage(String collegeId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("startDate").ascending());
        Page<Event> eventsPage = eventRepository.findByCollegeId(collegeId, pageable);
        
        List<EventResponse> events = eventsPage.getContent().stream()
                .map(EventResponse::fromEntity)
                .collect(Collectors.toList());
        
        return PagedResponse.<EventResponse>builder()
                .content(events)
                .page(page)
                .size(size)
                .totalElements(eventsPage.getTotalElements())
                .totalPages(eventsPage.getTotalPages())
                .last(eventsPage.isLast())
                .build();
    }
    
    /**
     * Get upcoming events
     */
    @Transactional(readOnly = true)
    public List<EventResponse> getUpcomingEvents(String collegeId, Long studentId) {
        List<Event> events = eventRepository.findUpcomingEvents(collegeId, LocalDateTime.now());
        
        return events.stream()
                .map(event -> {
                    EventResponse response = EventResponse.fromEntity(event);
                    if (studentId != null) {
                        response.setIsRegistered(eventRegistrationRepository
                                .existsByEventIdAndStudentId(event.getId(), studentId));
                        response.setCanRegister(canRegister(event, studentId));
                    }
                    return response;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Get events for calendar (date range)
     */
    @Transactional(readOnly = true)
    public List<EventResponse> getEventsForCalendar(String collegeId, LocalDateTime start, LocalDateTime end) {
        return eventRepository.findEventsInDateRange(collegeId, start, end).stream()
                .map(EventResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get event by ID
     */
    @Transactional(readOnly = true)
    public EventResponse getEventById(Long id, String collegeId, Long studentId) {
        Event event = eventRepository.findById(id)
                .filter(e -> e.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        
        EventResponse response = EventResponse.fromEntity(event);
        if (studentId != null) {
            response.setIsRegistered(eventRegistrationRepository
                    .existsByEventIdAndStudentId(event.getId(), studentId));
            response.setCanRegister(canRegister(event, studentId));
        }
        return response;
    }
    
    /**
     * Update event
     */
    public EventResponse updateEvent(Long id, EventRequest request, User user) {
        Event event = eventRepository.findById(id)
                .filter(e -> e.getCollegeId().equals(user.getCollegeId()))
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setEventType(request.getEventType());
        event.setStartDate(request.getStartDate());
        event.setEndDate(request.getEndDate());
        event.setIsAllDay(request.getIsAllDay());
        event.setLocationType(request.getLocationType());
        event.setVenue(request.getVenue());
        event.setRoom(request.getRoom());
        event.setBuilding(request.getBuilding());
        event.setOnlineLink(request.getOnlineLink());
        event.setPlatform(request.getPlatform());
        event.setRelatedJobId(request.getRelatedJobId());
        event.setRelatedDriveId(request.getRelatedDriveId());
        event.setCompanyName(request.getCompanyName());
        event.setCompanyLogoUrl(request.getCompanyLogoUrl());
        event.setTargetAudience(request.getTargetAudience());
        event.setTargetBranches(request.getTargetBranches());
        event.setTargetYears(request.getTargetYears());
        event.setMinCgpa(request.getMinCgpa());
        event.setMaxBacklogs(request.getMaxBacklogs());
        event.setCapacity(request.getCapacity());
        event.setRegistrationRequired(request.getRegistrationRequired());
        event.setRegistrationDeadline(request.getRegistrationDeadline());
        event.setStatus(request.getStatus());
        event.setIsPublished(request.getIsPublished());
        event.setColor(request.getColor());
        event.setPriority(request.getPriority());
        event.setNotes(request.getNotes());
        
        event = eventRepository.save(event);
        log.info("Updated event: {} by user: {}", id, user.getEmail());
        
        return EventResponse.fromEntity(event);
    }
    
    /**
     * Delete event
     */
    public void deleteEvent(Long id, String collegeId) {
        Event event = eventRepository.findById(id)
                .filter(e -> e.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        
        eventRegistrationRepository.deleteByEventId(id);
        eventRepository.delete(event);
        log.info("Deleted event: {}", id);
    }
    
    /**
     * Register for event
     */
    public void registerForEvent(Long eventId, Long studentId, String collegeId) {
        Event event = eventRepository.findById(eventId)
                .filter(e -> e.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        
        if (!canRegister(event, studentId)) {
            throw new IllegalArgumentException("Cannot register for this event");
        }
        
        if (eventRegistrationRepository.existsByEventIdAndStudentId(eventId, studentId)) {
            throw new IllegalArgumentException("Already registered for this event");
        }
        
        EventRegistration registration = EventRegistration.builder()
                .eventId(eventId)
                .studentId(studentId)
                .status(RegistrationStatus.REGISTERED)
                .build();
        
        eventRegistrationRepository.save(registration);
        
        event.setRegisteredCount(event.getRegisteredCount() + 1);
        eventRepository.save(event);
        
        log.info("Student {} registered for event {}", studentId, eventId);
    }
    
    /**
     * Cancel event registration
     */
    public void cancelRegistration(Long eventId, Long studentId, String collegeId) {
        Event event = eventRepository.findById(eventId)
                .filter(e -> e.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        
        EventRegistration registration = eventRegistrationRepository
                .findByEventIdAndStudentId(eventId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found"));
        
        registration.setStatus(RegistrationStatus.CANCELLED);
        eventRegistrationRepository.save(registration);
        
        event.setRegisteredCount(Math.max(0, event.getRegisteredCount() - 1));
        eventRepository.save(event);
        
        log.info("Student {} cancelled registration for event {}", studentId, eventId);
    }
    
    /**
     * Mark attendance
     */
    public void markAttendance(Long eventId, Long studentId, boolean attended) {
        EventRegistration registration = eventRegistrationRepository
                .findByEventIdAndStudentId(eventId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found"));
        
        registration.setStatus(attended ? RegistrationStatus.ATTENDED : RegistrationStatus.ABSENT);
        if (attended) {
            registration.setAttendedAt(LocalDateTime.now());
        }
        eventRegistrationRepository.save(registration);
    }
    
    /**
     * Search events
     */
    @Transactional(readOnly = true)
    public List<EventResponse> searchEvents(String collegeId, String search) {
        return eventRepository.searchEvents(collegeId, search).stream()
                .map(EventResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Update event status
     */
    public EventResponse updateEventStatus(Long id, EventStatus status, String collegeId) {
        Event event = eventRepository.findById(id)
                .filter(e -> e.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        
        event.setStatus(status);
        event = eventRepository.save(event);
        
        return EventResponse.fromEntity(event);
    }
    
    /**
     * Publish event
     */
    public EventResponse publishEvent(Long id, String collegeId) {
        Event event = eventRepository.findById(id)
                .filter(e -> e.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        
        event.setIsPublished(true);
        event = eventRepository.save(event);
        
        return EventResponse.fromEntity(event);
    }
    
    // Helper method to check if student can register
    private boolean canRegister(Event event, Long studentId) {
        if (!event.getRegistrationRequired()) return false;
        if (!event.getIsPublished()) return false;
        if (event.getStatus() != EventStatus.SCHEDULED) return false;
        
        LocalDateTime now = LocalDateTime.now();
        if (event.getRegistrationDeadline() != null && now.isAfter(event.getRegistrationDeadline())) {
            return false;
        }
        if (event.getStartDate().isBefore(now)) return false;
        
        if (event.getCapacity() != null && event.getRegisteredCount() >= event.getCapacity()) {
            return false;
        }
        
        return !eventRegistrationRepository.existsByEventIdAndStudentId(event.getId(), studentId);
    }
}
