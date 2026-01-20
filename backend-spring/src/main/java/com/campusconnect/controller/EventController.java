package com.campusconnect.controller;

import com.campusconnect.dto.request.EventRequest;
import com.campusconnect.dto.response.ApiResponse;
import com.campusconnect.dto.response.EventResponse;
import com.campusconnect.dto.response.PagedResponse;
import com.campusconnect.model.Event.EventStatus;
import com.campusconnect.model.User;
import com.campusconnect.security.CurrentUser;
import com.campusconnect.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
@Tag(name = "Events", description = "Event management APIs")
public class EventController {
    
    private final EventService eventService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Create event")
    public ResponseEntity<ApiResponse<EventResponse>> createEvent(
            @Valid @RequestBody EventRequest request,
            @CurrentUser User user) {
        
        EventResponse event = eventService.createEvent(request, user);
        return ResponseEntity.ok(ApiResponse.success("Event created successfully", event));
    }
    
    @GetMapping
    @Operation(summary = "Get all events")
    public ResponseEntity<ApiResponse<List<EventResponse>>> getAllEvents(
            @CurrentUser User user) {
        
        List<EventResponse> events = eventService.getAllEvents(user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success(events));
    }
    
    @GetMapping("/page")
    @Operation(summary = "Get events with pagination")
    public ResponseEntity<ApiResponse<PagedResponse<EventResponse>>> getEventsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @CurrentUser User user) {
        
        PagedResponse<EventResponse> events = eventService
                .getEventsPage(user.getCollegeId(), page, size);
        return ResponseEntity.ok(ApiResponse.success(events));
    }
    
    @GetMapping("/upcoming")
    @Operation(summary = "Get upcoming events")
    public ResponseEntity<ApiResponse<List<EventResponse>>> getUpcomingEvents(
            @CurrentUser User user) {
        
        Long studentId = user.getRole().name().equals("STUDENT") ? user.getId() : null;
        List<EventResponse> events = eventService.getUpcomingEvents(user.getCollegeId(), studentId);
        return ResponseEntity.ok(ApiResponse.success(events));
    }
    
    @GetMapping("/calendar")
    @Operation(summary = "Get events for calendar view")
    public ResponseEntity<ApiResponse<List<EventResponse>>> getEventsForCalendar(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
            @CurrentUser User user) {
        
        List<EventResponse> events = eventService.getEventsForCalendar(user.getCollegeId(), start, end);
        return ResponseEntity.ok(ApiResponse.success(events));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get event by ID")
    public ResponseEntity<ApiResponse<EventResponse>> getEventById(
            @PathVariable Long id,
            @CurrentUser User user) {
        
        Long studentId = user.getRole().name().equals("STUDENT") ? user.getId() : null;
        EventResponse event = eventService.getEventById(id, user.getCollegeId(), studentId);
        return ResponseEntity.ok(ApiResponse.success(event));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Update event")
    public ResponseEntity<ApiResponse<EventResponse>> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventRequest request,
            @CurrentUser User user) {
        
        EventResponse event = eventService.updateEvent(id, request, user);
        return ResponseEntity.ok(ApiResponse.success("Event updated successfully", event));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Delete event")
    public ResponseEntity<ApiResponse<Void>> deleteEvent(
            @PathVariable Long id,
            @CurrentUser User user) {
        
        eventService.deleteEvent(id, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success("Event deleted successfully", null));
    }
    
    @PostMapping("/{id}/register")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Register for event")
    public ResponseEntity<ApiResponse<Void>> registerForEvent(
            @PathVariable Long id,
            @CurrentUser User user) {
        
        eventService.registerForEvent(id, user.getId(), user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success("Registered successfully", null));
    }
    
    @PostMapping("/{id}/cancel-registration")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Cancel event registration")
    public ResponseEntity<ApiResponse<Void>> cancelRegistration(
            @PathVariable Long id,
            @CurrentUser User user) {
        
        eventService.cancelRegistration(id, user.getId(), user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success("Registration cancelled", null));
    }
    
    @PostMapping("/{id}/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Update event status")
    public ResponseEntity<ApiResponse<EventResponse>> updateEventStatus(
            @PathVariable Long id,
            @PathVariable EventStatus status,
            @CurrentUser User user) {
        
        EventResponse event = eventService.updateEventStatus(id, status, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success("Status updated", event));
    }
    
    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Publish event")
    public ResponseEntity<ApiResponse<EventResponse>> publishEvent(
            @PathVariable Long id,
            @CurrentUser User user) {
        
        EventResponse event = eventService.publishEvent(id, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success("Event published", event));
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search events")
    public ResponseEntity<ApiResponse<List<EventResponse>>> searchEvents(
            @RequestParam String q,
            @CurrentUser User user) {
        
        List<EventResponse> events = eventService.searchEvents(user.getCollegeId(), q);
        return ResponseEntity.ok(ApiResponse.success(events));
    }
    
    @PostMapping("/{eventId}/attendance/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Mark student attendance")
    public ResponseEntity<ApiResponse<Void>> markAttendance(
            @PathVariable Long eventId,
            @PathVariable Long studentId,
            @RequestParam boolean attended) {
        
        eventService.markAttendance(eventId, studentId, attended);
        return ResponseEntity.ok(ApiResponse.success("Attendance marked", null));
    }
}
