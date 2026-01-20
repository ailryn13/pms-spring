package com.campusconnect.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlacementStatisticsResponse {
    
    // Overview
    private Integer totalStudents;
    private Integer placedStudents;
    private Integer notPlacedStudents;
    private Integer eligibleStudents;
    private Integer optedOutStudents;
    private Integer barredStudents;
    private BigDecimal placementPercentage;
    
    // Package statistics
    private BigDecimal averagePackage;
    private BigDecimal highestPackage;
    private BigDecimal lowestPackage;
    private BigDecimal medianPackage;
    
    // Placement type breakdown
    private Integer dreamPlacements;
    private Integer superDreamPlacements;
    private Integer normalPlacements;
    private Integer internshipPlacements;
    private Integer ppoPlacements;
    
    // Multiple offers
    private Integer studentsWithMultipleOffers;
    private Integer totalOffers;
    
    // Branch-wise statistics
    private List<BranchStats> branchStatistics;
    
    // Company-wise statistics
    private List<CompanyStats> topCompanies;
    
    // Monthly trends
    private List<MonthlyTrend> monthlyTrends;
    
    // Gender statistics
    private GenderStats genderStatistics;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BranchStats {
        private String branch;
        private Integer total;
        private Integer placed;
        private BigDecimal percentage;
        private BigDecimal averagePackage;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CompanyStats {
        private String companyName;
        private Integer studentsHired;
        private BigDecimal averagePackage;
        private BigDecimal highestPackage;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MonthlyTrend {
        private String month;
        private Integer placements;
        private Integer offers;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GenderStats {
        private Integer malePlaced;
        private Integer femalePlaced;
        private Integer otherPlaced;
        private Integer maleTotal;
        private Integer femaleTotal;
        private Integer otherTotal;
    }
}
