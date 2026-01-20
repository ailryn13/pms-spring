package com.campusconnect.controller;

import com.campusconnect.dto.request.CollegeRequest;
import com.campusconnect.dto.response.CollegeResponse;
import com.campusconnect.model.User;
import com.campusconnect.security.CurrentUser;
import com.campusconnect.service.SuperAdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for Super Admin operations.
 * All endpoints require SUPER_ADMIN role.
 */
@RestController
@RequestMapping("/api/v1/super-admin")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class SuperAdminController {
    
    private final SuperAdminService superAdminService;
    
    // ============== College Management ==============
    
    @GetMapping("/colleges")
    public ResponseEntity<Page<CollegeResponse>> getAllColleges(Pageable pageable) {
        return ResponseEntity.ok(superAdminService.getAllColleges(pageable));
    }
    
    @GetMapping("/colleges/{collegeId}")
    public ResponseEntity<CollegeResponse> getCollege(@PathVariable String collegeId) {
        return ResponseEntity.ok(superAdminService.getCollegeById(collegeId));
    }
    
    @PostMapping("/colleges")
    public ResponseEntity<CollegeResponse> createCollege(
            @Valid @RequestBody CollegeRequest request,
            @CurrentUser User superAdmin) {
        CollegeResponse response = superAdminService.createCollege(request, superAdmin);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PutMapping("/colleges/{collegeId}")
    public ResponseEntity<CollegeResponse> updateCollege(
            @PathVariable String collegeId,
            @Valid @RequestBody CollegeRequest request,
            @CurrentUser User superAdmin) {
        return ResponseEntity.ok(superAdminService.updateCollege(collegeId, request, superAdmin));
    }
    
    @PostMapping("/colleges/{collegeId}/activate")
    public ResponseEntity<CollegeResponse> activateCollege(
            @PathVariable String collegeId,
            @CurrentUser User superAdmin) {
        return ResponseEntity.ok(superAdminService.activateCollege(collegeId, superAdmin));
    }
    
    @PostMapping("/colleges/{collegeId}/deactivate")
    public ResponseEntity<CollegeResponse> deactivateCollege(
            @PathVariable String collegeId,
            @CurrentUser User superAdmin) {
        return ResponseEntity.ok(superAdminService.deactivateCollege(collegeId, superAdmin));
    }
    
    @DeleteMapping("/colleges/{collegeId}")
    public ResponseEntity<Void> deleteCollege(
            @PathVariable String collegeId,
            @CurrentUser User superAdmin) {
        superAdminService.deleteCollege(collegeId, superAdmin);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/colleges/search")
    public ResponseEntity<List<CollegeResponse>> searchColleges(@RequestParam String q) {
        return ResponseEntity.ok(superAdminService.searchColleges(q));
    }
    
    // ============== Statistics ==============
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getSystemStats() {
        return ResponseEntity.ok(superAdminService.getSystemStats());
    }
    
    @GetMapping("/stats/college/{collegeId}")
    public ResponseEntity<Map<String, Object>> getCollegeStats(@PathVariable String collegeId) {
        return ResponseEntity.ok(superAdminService.getCollegeStats(collegeId));
    }
    
    // ============== User Management ==============
    
    @GetMapping("/users")
    public ResponseEntity<Page<Map<String, Object>>> getAllUsers(Pageable pageable) {
        return ResponseEntity.ok(superAdminService.getAllUsers(pageable));
    }
}
