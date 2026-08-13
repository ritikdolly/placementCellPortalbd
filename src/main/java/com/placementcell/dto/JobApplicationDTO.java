package com.placementcell.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobApplicationDTO {
    private Long id;
    private Long studentId;
    private String studentName;
    private String registrationNo;
    private String department;
    private String branch;
    private Double cgpa;
    private Long jobId;
    private String jobTitle;
    private String companyName;
    private String resumeUrl;
    private String status;
    private String feedback;
    private String appliedAt;
    private String updatedAt;
}
