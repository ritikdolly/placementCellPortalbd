package com.placementcell.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobDTO {
    private Long id;
    private String companyName;
    private String companyLogo;
    private String companyWebsite;
    private Long companyId;
    private Long hrId;
    private String hrName;

    // Job info
    private String title;
    private String description;
    private String responsibilities;
    private String requiredSkills;
    private String preferredSkills;
    private String technologyStack;
    private String employmentType;
    private String workLocation;
    private String workLocationType;
    private String salaryCtc;
    private String internshipStipend;
    private String experienceRequired;
    private Integer numVacancies;

    // Dates
    private String applicationStartDate;
    private String applicationDeadline;
    private String driveDate;
    private String selectionProcess;
    private String testDate;
    private String interviewDate;

    private String jdFileUrl;
    private String status;
    private String remarks;
    private String createdAt;

    // Eligibility
    private JobEligibilityDTO eligibility;

    // Counts
    private Long applicationCount;

    // Eligibility result for student views
    private Boolean isEligible;
    private List<String> eligibilityReasons;
}
