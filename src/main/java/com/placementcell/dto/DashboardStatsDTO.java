package com.placementcell.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDTO {
    private long totalStudents;
    private long placedStudents;
    private long unplacedStudents;
    private double placementPercentage;
    private long totalCompanies;
    private long totalJobs;
    private long publishedJobs;
    private long pendingJobs;
    private long totalApplications;
    private long totalHRs;

    // Package stats
    private Double highestPackage;
    private Double averagePackage;
    private Double lowestPackage;

    // Department-wise
    private List<Map<String, Object>> departmentStats;

    // Company-wise
    private List<Map<String, Object>> companyStats;

    // Branch-wise
    private List<Map<String, Object>> branchStats;

    // Recent activities
    private List<Map<String, Object>> recentActivities;
}
