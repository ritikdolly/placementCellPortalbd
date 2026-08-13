package com.placementcell.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobEligibilityDTO {
    private String eligibleSchools;
    private String eligibleDepartments;
    private String eligibleBranches;
    private String eligiblePrograms;
    private String eligibleSemesters;
    private String eligibleBatches;
    private Integer eligibleGraduationYear;
    private Double minCgpa;
    private Double minPercentage;
    private Integer maxActiveBacklogs;
    private Integer maxTotalBacklogs;
    private String requiredSkills;
    private String otherRequirements;
    private String programSpecificEligibility;
}
