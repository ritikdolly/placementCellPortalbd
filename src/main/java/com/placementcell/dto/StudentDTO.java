package com.placementcell.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentDTO {
    private Long id;
    private Long userId;
    private String fullName;
    private String registrationNo;
    private String email;
    private String mobileNo;
    private String dateOfBirth;
    private String gender;
    private String address;
    private String city;
    private String state;
    private String pincode;

    // Academic
    private String university;
    private String school;
    private String department;
    private String branch;
    private String program;
    private String batch;
    private Integer currentSemester;
    private Integer graduationYear;
    private Double currentCgpa;
    private Double lastSemesterCgpa;
    private Double overallCgpa;
    private Double overallPercentage;
    private Integer activeBacklogs;
    private Integer totalBacklogs;

    private String resumeUrl;
    private boolean profileComplete;
    private String placementStatus;
    private String createdAt;
}
