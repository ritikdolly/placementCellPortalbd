package com.placementcell.dto.auth;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class HRRegisterRequest {
    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Mobile number is required")
    private String mobileNo;

    private String designation;

    // Company Information
    @NotBlank(message = "Company name is required")
    private String companyName;
    private String companyWebsite;
    private String companyAddress;
    private String companyDescription;
    private String companyIndustry;

    // Account
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @NotBlank(message = "Confirm password is required")
    private String confirmPassword;
}
