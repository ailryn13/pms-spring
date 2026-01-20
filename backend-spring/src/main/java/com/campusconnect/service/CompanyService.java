package com.campusconnect.service;

import com.campusconnect.dto.request.CompanyRequest;
import com.campusconnect.dto.response.CompanyResponse;
import com.campusconnect.dto.response.PagedResponse;
import com.campusconnect.exception.ResourceNotFoundException;
import com.campusconnect.model.Company;
import com.campusconnect.model.Company.CompanyStatus;
import com.campusconnect.model.User;
import com.campusconnect.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CompanyService {
    
    private final CompanyRepository companyRepository;
    
    /**
     * Create a new company
     */
    public CompanyResponse createCompany(CompanyRequest request, User user) {
        // Check if company with same name exists
        if (companyRepository.existsByCollegeIdAndNameIgnoreCase(user.getCollegeId(), request.getName())) {
            throw new IllegalArgumentException("Company with this name already exists");
        }
        
        Company company = Company.builder()
                .collegeId(user.getCollegeId())
                .name(request.getName())
                .displayName(request.getDisplayName())
                .logoUrl(request.getLogoUrl())
                .website(request.getWebsite())
                .industry(request.getIndustry())
                .companySize(request.getCompanySize())
                .description(request.getDescription())
                .hqCity(request.getHqCity())
                .hqState(request.getHqState())
                .hqCountry(request.getHqCountry())
                .contactPersonName(request.getContactPersonName())
                .contactPersonDesignation(request.getContactPersonDesignation())
                .contactPersonEmail(request.getContactPersonEmail())
                .contactPersonPhone(request.getContactPersonPhone())
                .addressStreet(request.getAddressStreet())
                .addressCity(request.getAddressCity())
                .addressState(request.getAddressState())
                .addressPincode(request.getAddressPincode())
                .addressCountry(request.getAddressCountry())
                .tier(request.getTier())
                .preferredBranches(request.getPreferredBranches())
                .preferredSkills(request.getPreferredSkills())
                .minimumCgpa(request.getMinimumCgpa())
                .allowBacklogs(request.getAllowBacklogs())
                .maxBacklogs(request.getMaxBacklogs())
                .linkedinUrl(request.getLinkedinUrl())
                .twitterUrl(request.getTwitterUrl())
                .status(request.getStatus())
                .notes(request.getNotes())
                .createdById(user.getId())
                .build();
        
        company = companyRepository.save(company);
        log.info("Created company: {} by user: {}", company.getId(), user.getEmail());
        
        return CompanyResponse.fromEntity(company);
    }
    
    /**
     * Get all companies for a college
     */
    @Transactional(readOnly = true)
    public List<CompanyResponse> getAllCompanies(String collegeId) {
        return companyRepository.findByCollegeIdOrderByNameAsc(collegeId).stream()
                .map(CompanyResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get companies with pagination
     */
    @Transactional(readOnly = true)
    public PagedResponse<CompanyResponse> getCompaniesPage(String collegeId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<Company> companiesPage = companyRepository.findByCollegeId(collegeId, pageable);
        
        List<CompanyResponse> companies = companiesPage.getContent().stream()
                .map(CompanyResponse::fromEntity)
                .collect(Collectors.toList());
        
        return PagedResponse.<CompanyResponse>builder()
                .content(companies)
                .page(page)
                .size(size)
                .totalElements(companiesPage.getTotalElements())
                .totalPages(companiesPage.getTotalPages())
                .last(companiesPage.isLast())
                .build();
    }
    
    /**
     * Get active companies
     */
    @Transactional(readOnly = true)
    public List<CompanyResponse> getActiveCompanies(String collegeId) {
        return companyRepository.findByCollegeIdAndStatusOrderByNameAsc(collegeId, CompanyStatus.ACTIVE)
                .stream()
                .map(CompanyResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get company by ID
     */
    @Transactional(readOnly = true)
    public CompanyResponse getCompanyById(Long id, String collegeId) {
        Company company = companyRepository.findById(id)
                .filter(c -> c.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        
        return CompanyResponse.fromEntity(company);
    }
    
    /**
     * Update company
     */
    public CompanyResponse updateCompany(Long id, CompanyRequest request, User user) {
        Company company = companyRepository.findById(id)
                .filter(c -> c.getCollegeId().equals(user.getCollegeId()))
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        
        // Check if another company with same name exists
        companyRepository.findByCollegeIdAndNameIgnoreCase(user.getCollegeId(), request.getName())
                .filter(c -> !c.getId().equals(id))
                .ifPresent(c -> {
                    throw new IllegalArgumentException("Another company with this name already exists");
                });
        
        company.setName(request.getName());
        company.setDisplayName(request.getDisplayName());
        company.setLogoUrl(request.getLogoUrl());
        company.setWebsite(request.getWebsite());
        company.setIndustry(request.getIndustry());
        company.setCompanySize(request.getCompanySize());
        company.setDescription(request.getDescription());
        company.setHqCity(request.getHqCity());
        company.setHqState(request.getHqState());
        company.setHqCountry(request.getHqCountry());
        company.setContactPersonName(request.getContactPersonName());
        company.setContactPersonDesignation(request.getContactPersonDesignation());
        company.setContactPersonEmail(request.getContactPersonEmail());
        company.setContactPersonPhone(request.getContactPersonPhone());
        company.setAddressStreet(request.getAddressStreet());
        company.setAddressCity(request.getAddressCity());
        company.setAddressState(request.getAddressState());
        company.setAddressPincode(request.getAddressPincode());
        company.setAddressCountry(request.getAddressCountry());
        company.setTier(request.getTier());
        company.setPreferredBranches(request.getPreferredBranches());
        company.setPreferredSkills(request.getPreferredSkills());
        company.setMinimumCgpa(request.getMinimumCgpa());
        company.setAllowBacklogs(request.getAllowBacklogs());
        company.setMaxBacklogs(request.getMaxBacklogs());
        company.setLinkedinUrl(request.getLinkedinUrl());
        company.setTwitterUrl(request.getTwitterUrl());
        company.setStatus(request.getStatus());
        company.setNotes(request.getNotes());
        company.setLastModifiedById(user.getId());
        
        company = companyRepository.save(company);
        log.info("Updated company: {} by user: {}", id, user.getEmail());
        
        return CompanyResponse.fromEntity(company);
    }
    
    /**
     * Delete company
     */
    public void deleteCompany(Long id, String collegeId) {
        Company company = companyRepository.findById(id)
                .filter(c -> c.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        
        companyRepository.delete(company);
        log.info("Deleted company: {}", id);
    }
    
    /**
     * Search companies
     */
    @Transactional(readOnly = true)
    public PagedResponse<CompanyResponse> searchCompanies(String collegeId, String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Company> companiesPage = companyRepository.searchCompanies(collegeId, search, pageable);
        
        List<CompanyResponse> companies = companiesPage.getContent().stream()
                .map(CompanyResponse::fromEntity)
                .collect(Collectors.toList());
        
        return PagedResponse.<CompanyResponse>builder()
                .content(companies)
                .page(page)
                .size(size)
                .totalElements(companiesPage.getTotalElements())
                .totalPages(companiesPage.getTotalPages())
                .last(companiesPage.isLast())
                .build();
    }
    
    /**
     * Blacklist company
     */
    public CompanyResponse blacklistCompany(Long id, String reason, String collegeId) {
        Company company = companyRepository.findById(id)
                .filter(c -> c.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        
        company.setStatus(CompanyStatus.BLACKLISTED);
        company.setBlacklistReason(reason);
        company = companyRepository.save(company);
        
        return CompanyResponse.fromEntity(company);
    }
    
    /**
     * Activate company
     */
    public CompanyResponse activateCompany(Long id, String collegeId) {
        Company company = companyRepository.findById(id)
                .filter(c -> c.getCollegeId().equals(collegeId))
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        
        company.setStatus(CompanyStatus.ACTIVE);
        company.setBlacklistReason(null);
        company = companyRepository.save(company);
        
        return CompanyResponse.fromEntity(company);
    }
    
    /**
     * Get top companies by students hired
     */
    @Transactional(readOnly = true)
    public List<CompanyResponse> getTopCompanies(String collegeId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return companyRepository.findTopCompaniesByStudentsHired(collegeId, pageable).stream()
                .map(CompanyResponse::fromEntity)
                .collect(Collectors.toList());
    }
}
