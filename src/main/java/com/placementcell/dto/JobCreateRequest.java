package com.placementcell.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobCreateRequest {
    // Job Info
    @NotBlank(message = "Title is required")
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

    // Eligibility
    private JobEligibilityDTO eligibility;
}
