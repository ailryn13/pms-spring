package com.campusconnect.controller;

import com.campusconnect.dto.response.ApiResponse;
import com.campusconnect.dto.response.CollegeResponse;
import com.campusconnect.model.College;
import com.campusconnect.repository.CollegeRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/public")
@RequiredArgsConstructor
@Tag(name = "Public", description = "Public APIs (no authentication required)")
public class PublicController {
    
    private final CollegeRepository collegeRepository;
    
    @GetMapping("/colleges")
    @Operation(summary = "Get all active colleges")
    public ResponseEntity<ApiResponse<List<CollegeResponse>>> getActiveColleges() {
        List<College> colleges = collegeRepository.findByIsActiveTrue();
        List<CollegeResponse> response = colleges.stream()
                .map(CollegeResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/colleges/{code}")
    @Operation(summary = "Get college by code")
    public ResponseEntity<ApiResponse<CollegeResponse>> getCollegeByCode(@PathVariable String code) {
        College college = collegeRepository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("College not found"));
        return ResponseEntity.ok(ApiResponse.success(CollegeResponse.fromEntity(college)));
    }
    
    @GetMapping("/health")
    @Operation(summary = "Health check")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(ApiResponse.success("Service is healthy"));
    }
}
