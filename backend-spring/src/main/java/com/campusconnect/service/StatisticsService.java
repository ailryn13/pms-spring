package com.campusconnect.service;

import com.campusconnect.dto.response.PlacementStatisticsResponse;
import com.campusconnect.dto.response.PlacementStatisticsResponse.*;
import com.campusconnect.model.Application;
import com.campusconnect.model.JobDrive;
import com.campusconnect.model.Student;
import com.campusconnect.repository.ApplicationRepository;
import com.campusconnect.repository.CompanyRepository;
import com.campusconnect.repository.JobDriveRepository;
import com.campusconnect.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class StatisticsService {
    
    private final StudentRepository studentRepository;
    private final ApplicationRepository applicationRepository;
    private final JobDriveRepository jobDriveRepository;
    private final CompanyRepository companyRepository;
    
    /**
     * Get comprehensive placement statistics
     */
    @Cacheable(value = "statistics", key = "#collegeId + '_' + #year + '_' + #branch")
    public PlacementStatisticsResponse getPlacementStatistics(String collegeId, Integer year, String branch) {
        // Get all students with optional filters
        List<Student> allStudents = getFilteredStudents(collegeId, year, branch);
        
        if (allStudents.isEmpty()) {
            return buildEmptyStatistics();
        }
        
        // Count by placement status
        Map<String, Long> statusCounts = allStudents.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getPlacementStatus() != null ? s.getPlacementStatus() : "UNKNOWN",
                        Collectors.counting()
                ));
        
        int totalStudents = allStudents.size();
        int placedStudents = statusCounts.getOrDefault("PLACED", 0L).intValue();
        int notPlacedStudents = statusCounts.getOrDefault("NOT_PLACED", 0L).intValue();
        int eligibleStudents = statusCounts.getOrDefault("ELIGIBLE", 0L).intValue();
        int optedOutStudents = statusCounts.getOrDefault("OPTED_OUT", 0L).intValue();
        int barredStudents = statusCounts.getOrDefault("BARRED", 0L).intValue();
        
        // Calculate placement percentage
        BigDecimal placementPercentage = totalStudents > 0 
                ? BigDecimal.valueOf(placedStudents * 100.0 / totalStudents).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        
        // Package statistics
        List<BigDecimal> packages = allStudents.stream()
                .filter(s -> "PLACED".equals(s.getPlacementStatus()) && s.getOfferCtc() != null)
                .map(Student::getOfferCtc)
                .sorted()
                .collect(Collectors.toList());
        
        BigDecimal averagePackage = BigDecimal.ZERO;
        BigDecimal highestPackage = BigDecimal.ZERO;
        BigDecimal lowestPackage = BigDecimal.ZERO;
        BigDecimal medianPackage = BigDecimal.ZERO;
        
        if (!packages.isEmpty()) {
            averagePackage = packages.stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(packages.size()), 2, RoundingMode.HALF_UP);
            highestPackage = Collections.max(packages);
            lowestPackage = Collections.min(packages);
            medianPackage = packages.get(packages.size() / 2);
        }
        
        // Placement type breakdown
        Map<String, Long> typeCounts = allStudents.stream()
                .filter(s -> s.getPlacementType() != null)
                .collect(Collectors.groupingBy(Student::getPlacementType, Collectors.counting()));
        
        int dreamPlacements = typeCounts.getOrDefault("DREAM", 0L).intValue();
        int superDreamPlacements = typeCounts.getOrDefault("SUPER_DREAM", 0L).intValue();
        int normalPlacements = typeCounts.getOrDefault("NORMAL", 0L).intValue();
        int internshipPlacements = typeCounts.getOrDefault("INTERNSHIP", 0L).intValue();
        int ppoPlacements = typeCounts.getOrDefault("PPO", 0L).intValue();
        
        // Branch-wise statistics
        List<BranchStats> branchStats = getBranchStatistics(allStudents);
        
        // Company-wise statistics (top companies)
        List<CompanyStats> companyStats = getTopCompaniesStats(allStudents);
        
        // Gender statistics
        GenderStats genderStats = getGenderStatistics(allStudents);
        
        return PlacementStatisticsResponse.builder()
                .totalStudents(totalStudents)
                .placedStudents(placedStudents)
                .notPlacedStudents(notPlacedStudents)
                .eligibleStudents(eligibleStudents)
                .optedOutStudents(optedOutStudents)
                .barredStudents(barredStudents)
                .placementPercentage(placementPercentage)
                .averagePackage(averagePackage)
                .highestPackage(highestPackage)
                .lowestPackage(lowestPackage)
                .medianPackage(medianPackage)
                .dreamPlacements(dreamPlacements)
                .superDreamPlacements(superDreamPlacements)
                .normalPlacements(normalPlacements)
                .internshipPlacements(internshipPlacements)
                .ppoPlacements(ppoPlacements)
                .branchStatistics(branchStats)
                .topCompanies(companyStats)
                .genderStatistics(genderStats)
                .build();
    }
    
    /**
     * Get dashboard quick stats
     */
    public Map<String, Object> getDashboardStats(String collegeId) {
        Map<String, Object> stats = new HashMap<>();
        
        long totalStudents = studentRepository.countByCollegeId(collegeId);
        long verifiedStudents = studentRepository.countByCollegeIdAndIsVerifiedTrue(collegeId);
        long activeJobs = jobDriveRepository.countByCollegeIdAndStatus(collegeId, JobDrive.JobStatus.OPEN);
        long totalCompanies = companyRepository.countByCollegeId(collegeId);
        
        stats.put("totalStudents", totalStudents);
        stats.put("verifiedStudents", verifiedStudents);
        stats.put("activeJobs", activeJobs);
        stats.put("totalCompanies", totalCompanies);
        
        return stats;
    }
    
    // Helper methods
    private List<Student> getFilteredStudents(String collegeId, Integer year, String branch) {
        List<Student> students = studentRepository.findByCollegeId(collegeId);
        
        if (year != null) {
            students = students.stream()
                    .filter(s -> year.equals(s.getCurrentYear()))
                    .collect(Collectors.toList());
        }
        
        if (branch != null && !branch.isEmpty()) {
            students = students.stream()
                    .filter(s -> branch.equals(s.getBranch()))
                    .collect(Collectors.toList());
        }
        
        return students;
    }
    
    private List<BranchStats> getBranchStatistics(List<Student> students) {
        Map<String, List<Student>> byBranch = students.stream()
                .filter(s -> s.getBranch() != null)
                .collect(Collectors.groupingBy(Student::getBranch));
        
        return byBranch.entrySet().stream()
                .map(entry -> {
                    String branch = entry.getKey();
                    List<Student> branchStudents = entry.getValue();
                    int total = branchStudents.size();
                    int placed = (int) branchStudents.stream()
                            .filter(s -> "PLACED".equals(s.getPlacementStatus()))
                            .count();
                    
                    BigDecimal percentage = total > 0
                            ? BigDecimal.valueOf(placed * 100.0 / total).setScale(2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    
                    BigDecimal avgPackage = branchStudents.stream()
                            .filter(s -> "PLACED".equals(s.getPlacementStatus()) && s.getOfferCtc() != null)
                            .map(Student::getOfferCtc)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    
                    long placedWithPackage = branchStudents.stream()
                            .filter(s -> "PLACED".equals(s.getPlacementStatus()) && s.getOfferCtc() != null)
                            .count();
                    
                    if (placedWithPackage > 0) {
                        avgPackage = avgPackage.divide(BigDecimal.valueOf(placedWithPackage), 2, RoundingMode.HALF_UP);
                    }
                    
                    return BranchStats.builder()
                            .branch(branch)
                            .total(total)
                            .placed(placed)
                            .percentage(percentage)
                            .averagePackage(avgPackage)
                            .build();
                })
                .sorted((a, b) -> b.getPlaced().compareTo(a.getPlaced()))
                .collect(Collectors.toList());
    }
    
    private List<CompanyStats> getTopCompaniesStats(List<Student> students) {
        Map<String, List<Student>> byCompany = students.stream()
                .filter(s -> "PLACED".equals(s.getPlacementStatus()) && s.getPlacedCompany() != null)
                .collect(Collectors.groupingBy(Student::getPlacedCompany));
        
        return byCompany.entrySet().stream()
                .map(entry -> {
                    String company = entry.getKey();
                    List<Student> companyStudents = entry.getValue();
                    int hired = companyStudents.size();
                    
                    List<BigDecimal> packages = companyStudents.stream()
                            .filter(s -> s.getOfferCtc() != null)
                            .map(Student::getOfferCtc)
                            .collect(Collectors.toList());
                    
                    BigDecimal avgPackage = BigDecimal.ZERO;
                    BigDecimal highestPackage = BigDecimal.ZERO;
                    
                    if (!packages.isEmpty()) {
                        avgPackage = packages.stream()
                                .reduce(BigDecimal.ZERO, BigDecimal::add)
                                .divide(BigDecimal.valueOf(packages.size()), 2, RoundingMode.HALF_UP);
                        highestPackage = Collections.max(packages);
                    }
                    
                    return CompanyStats.builder()
                            .companyName(company)
                            .studentsHired(hired)
                            .averagePackage(avgPackage)
                            .highestPackage(highestPackage)
                            .build();
                })
                .sorted((a, b) -> b.getStudentsHired().compareTo(a.getStudentsHired()))
                .limit(10)
                .collect(Collectors.toList());
    }
    
    private GenderStats getGenderStatistics(List<Student> students) {
        Map<String, Long> genderCounts = students.stream()
                .filter(s -> s.getGender() != null)
                .collect(Collectors.groupingBy(Student::getGender, Collectors.counting()));
        
        Map<String, Long> genderPlacedCounts = students.stream()
                .filter(s -> s.getGender() != null && "PLACED".equals(s.getPlacementStatus()))
                .collect(Collectors.groupingBy(Student::getGender, Collectors.counting()));
        
        return GenderStats.builder()
                .maleTotal(genderCounts.getOrDefault("MALE", 0L).intValue())
                .femaleTotal(genderCounts.getOrDefault("FEMALE", 0L).intValue())
                .otherTotal(genderCounts.getOrDefault("OTHER", 0L).intValue())
                .malePlaced(genderPlacedCounts.getOrDefault("MALE", 0L).intValue())
                .femalePlaced(genderPlacedCounts.getOrDefault("FEMALE", 0L).intValue())
                .otherPlaced(genderPlacedCounts.getOrDefault("OTHER", 0L).intValue())
                .build();
    }
    
    private PlacementStatisticsResponse buildEmptyStatistics() {
        return PlacementStatisticsResponse.builder()
                .totalStudents(0)
                .placedStudents(0)
                .notPlacedStudents(0)
                .eligibleStudents(0)
                .optedOutStudents(0)
                .barredStudents(0)
                .placementPercentage(BigDecimal.ZERO)
                .averagePackage(BigDecimal.ZERO)
                .highestPackage(BigDecimal.ZERO)
                .lowestPackage(BigDecimal.ZERO)
                .medianPackage(BigDecimal.ZERO)
                .dreamPlacements(0)
                .superDreamPlacements(0)
                .normalPlacements(0)
                .internshipPlacements(0)
                .ppoPlacements(0)
                .branchStatistics(new ArrayList<>())
                .topCompanies(new ArrayList<>())
                .genderStatistics(GenderStats.builder()
                        .maleTotal(0).femaleTotal(0).otherTotal(0)
                        .malePlaced(0).femalePlaced(0).otherPlaced(0)
                        .build())
                .build();
    }
}
