package com.placementcell.dto.auth;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class StudentRegisterRequest {
    // Personal
    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Registration number is required")
    private String registrationNo;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Mobile number is required")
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

    // Account
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @NotBlank(message = "Confirm password is required")
    private String confirmPassword;
}
