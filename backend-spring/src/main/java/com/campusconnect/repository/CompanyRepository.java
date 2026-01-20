package com.campusconnect.repository;

import com.campusconnect.model.Company;
import com.campusconnect.model.Company.CompanyStatus;
import com.campusconnect.model.Company.CompanyTier;
import com.campusconnect.model.Company.Industry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    
    // Find by college
    Page<Company> findByCollegeId(String collegeId, Pageable pageable);
    
    List<Company> findByCollegeIdOrderByNameAsc(String collegeId);
    
    // Find by name
    Optional<Company> findByCollegeIdAndNameIgnoreCase(String collegeId, String name);
    
    // Find by status
    List<Company> findByCollegeIdAndStatus(String collegeId, CompanyStatus status);
    
    Page<Company> findByCollegeIdAndStatus(String collegeId, CompanyStatus status, Pageable pageable);
    
    // Find by tier
    List<Company> findByCollegeIdAndTier(String collegeId, CompanyTier tier);
    
    // Find by industry
    List<Company> findByCollegeIdAndIndustry(String collegeId, Industry industry);
    
    // Find active companies
    List<Company> findByCollegeIdAndStatusOrderByNameAsc(String collegeId, CompanyStatus status);
    
    // Search companies
    @Query("SELECT c FROM Company c WHERE c.collegeId = :collegeId " +
           "AND (LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(c.displayName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(c.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Company> searchCompanies(@Param("collegeId") String collegeId, 
                                   @Param("search") String search, 
                                   Pageable pageable);
    
    // Find companies with active jobs
    @Query("SELECT c FROM Company c WHERE c.collegeId = :collegeId AND c.activeJobs > 0")
    List<Company> findCompaniesWithActiveJobs(@Param("collegeId") String collegeId);
    
    // Statistics queries
    long countByCollegeId(String collegeId);
    
    long countByCollegeIdAndStatus(String collegeId, CompanyStatus status);
    
    long countByCollegeIdAndTier(String collegeId, CompanyTier tier);
    
    // Top companies by students hired
    @Query("SELECT c FROM Company c WHERE c.collegeId = :collegeId " +
           "ORDER BY c.totalStudentsHired DESC")
    List<Company> findTopCompaniesByStudentsHired(@Param("collegeId") String collegeId, Pageable pageable);
    
    // Check if company exists
    boolean existsByCollegeIdAndNameIgnoreCase(String collegeId, String name);
}
