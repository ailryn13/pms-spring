package com.campusconnect.controller;

import com.campusconnect.dto.request.CompanyRequest;
import com.campusconnect.dto.response.ApiResponse;
import com.campusconnect.dto.response.CompanyResponse;
import com.campusconnect.dto.response.PagedResponse;
import com.campusconnect.model.User;
import com.campusconnect.security.CurrentUser;
import com.campusconnect.service.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/companies")
@RequiredArgsConstructor
@Tag(name = "Companies", description = "Company management APIs")
public class CompanyController {
    
    private final CompanyService companyService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Create company")
    public ResponseEntity<ApiResponse<CompanyResponse>> createCompany(
            @Valid @RequestBody CompanyRequest request,
            @CurrentUser User user) {
        
        CompanyResponse company = companyService.createCompany(request, user);
        return ResponseEntity.ok(ApiResponse.success("Company created successfully", company));
    }
    
    @GetMapping
    @Operation(summary = "Get all companies")
    public ResponseEntity<ApiResponse<List<CompanyResponse>>> getAllCompanies(
            @CurrentUser User user) {
        
        List<CompanyResponse> companies = companyService.getAllCompanies(user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success(companies));
    }
    
    @GetMapping("/page")
    @Operation(summary = "Get companies with pagination")
    public ResponseEntity<ApiResponse<PagedResponse<CompanyResponse>>> getCompaniesPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @CurrentUser User user) {
        
        PagedResponse<CompanyResponse> companies = companyService
                .getCompaniesPage(user.getCollegeId(), page, size);
        return ResponseEntity.ok(ApiResponse.success(companies));
    }
    
    @GetMapping("/active")
    @Operation(summary = "Get active companies")
    public ResponseEntity<ApiResponse<List<CompanyResponse>>> getActiveCompanies(
            @CurrentUser User user) {
        
        List<CompanyResponse> companies = companyService.getActiveCompanies(user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success(companies));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get company by ID")
    public ResponseEntity<ApiResponse<CompanyResponse>> getCompanyById(
            @PathVariable Long id,
            @CurrentUser User user) {
        
        CompanyResponse company = companyService.getCompanyById(id, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success(company));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "Update company")
    public ResponseEntity<ApiResponse<CompanyResponse>> updateCompany(
            @PathVariable Long id,
            @Valid @RequestBody CompanyRequest request,
            @CurrentUser User user) {
        
        CompanyResponse company = companyService.updateCompany(id, request, user);
        return ResponseEntity.ok(ApiResponse.success("Company updated successfully", company));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete company")
    public ResponseEntity<ApiResponse<Void>> deleteCompany(
            @PathVariable Long id,
            @CurrentUser User user) {
        
        companyService.deleteCompany(id, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success("Company deleted successfully", null));
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search companies")
    public ResponseEntity<ApiResponse<PagedResponse<CompanyResponse>>> searchCompanies(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @CurrentUser User user) {
        
        PagedResponse<CompanyResponse> companies = companyService
                .searchCompanies(user.getCollegeId(), q, page, size);
        return ResponseEntity.ok(ApiResponse.success(companies));
    }
    
    @PostMapping("/{id}/blacklist")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Blacklist company")
    public ResponseEntity<ApiResponse<CompanyResponse>> blacklistCompany(
            @PathVariable Long id,
            @RequestParam String reason,
            @CurrentUser User user) {
        
        CompanyResponse company = companyService.blacklistCompany(id, reason, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success("Company blacklisted", company));
    }
    
    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate company")
    public ResponseEntity<ApiResponse<CompanyResponse>> activateCompany(
            @PathVariable Long id,
            @CurrentUser User user) {
        
        CompanyResponse company = companyService.activateCompany(id, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.success("Company activated", company));
    }
    
    @GetMapping("/top")
    @Operation(summary = "Get top companies by students hired")
    public ResponseEntity<ApiResponse<List<CompanyResponse>>> getTopCompanies(
            @RequestParam(defaultValue = "10") int limit,
            @CurrentUser User user) {
        
        List<CompanyResponse> companies = companyService.getTopCompanies(user.getCollegeId(), limit);
        return ResponseEntity.ok(ApiResponse.success(companies));
    }
}
