package com.placementcell.service;

import com.placementcell.dto.auth.*;
import com.placementcell.entity.*;
import com.placementcell.entity.enums.PlacementStatus;
import com.placementcell.entity.enums.Role;
import com.placementcell.exception.BadRequestException;
import com.placementcell.exception.DuplicateResourceException;
import com.placementcell.exception.ResourceNotFoundException;
import com.placementcell.repository.*;
import com.placementcell.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final HRRepository hrRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final AuditLogService auditLogService;
    private final EmailService emailService;

    @Transactional
    public AuthResponse registerStudent(StudentRegisterRequest request) {
        // Validate passwords match
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Passwords do not match");
        }

        // Check duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        // Check duplicate registration number
        if (studentRepository.existsByRegistrationNo(request.getRegistrationNo())) {
            throw new DuplicateResourceException("Registration number already exists: " + request.getRegistrationNo());
        }

        // Create User
        String otp = String.format("%06d", new java.util.Random().nextInt(999999));
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.ROLE_STUDENT)
                .isVerified(false)
                .isActive(true)
                .verificationToken(otp)
                .verificationTokenExpiry(LocalDateTime.now().plusMinutes(15))
                .build();
        user = userRepository.save(user);
        
        emailService.sendOtpEmail(user.getEmail(), otp);

        // Create Student profile
        Student student = Student.builder()
                .user(user)
                .fullName(request.getFullName())
                .registrationNo(request.getRegistrationNo())
                .mobileNo(request.getMobileNo())
                .university(request.getUniversity())
                .school(request.getSchool())
                .department(request.getDepartment())
                .branch(request.getBranch())
                .program(request.getProgram())
                .batch(request.getBatch())
                .currentSemester(request.getCurrentSemester())
                .graduationYear(request.getGraduationYear())
                .currentCgpa(request.getCurrentCgpa())
                .lastSemesterCgpa(request.getLastSemesterCgpa())
                .overallCgpa(request.getOverallCgpa())
                .overallPercentage(request.getOverallPercentage())
                .activeBacklogs(request.getActiveBacklogs() != null ? request.getActiveBacklogs() : 0)
                .totalBacklogs(request.getTotalBacklogs() != null ? request.getTotalBacklogs() : 0)
                .placementStatus(PlacementStatus.NOT_PLACED)
                .build();

        if (request.getDateOfBirth() != null && !request.getDateOfBirth().isBlank()) {
            student.setDateOfBirth(LocalDate.parse(request.getDateOfBirth()));
        }
        if (request.getGender() != null && !request.getGender().isBlank()) {
            student.setGender(com.placementcell.entity.enums.Gender.valueOf(request.getGender().toUpperCase()));
        }
        student.setAddress(request.getAddress());
        student.setCity(request.getCity());
        student.setState(request.getState());
        student.setPincode(request.getPincode());

        studentRepository.save(student);

        auditLogService.log(request.getEmail(), "STUDENT_REGISTERED", "Student", student.getId(), null, "REGISTERED", null);
        log.info("Student registered: {}", request.getEmail());

        // Generate JWT (student still needs email verification to fully access)
        String token = jwtUtils.generateToken(user.getEmail(), user.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole().name())
                .name(student.getFullName())
                .userId(user.getId())
                .verified(false)
                .message("Registration successful. Please verify your email with the OTP sent to you.")
                .build();
    }

    @Transactional
    public AuthResponse registerHR(HRRegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Passwords do not match");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        String otp = String.format("%06d", new java.util.Random().nextInt(999999));
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.ROLE_HR)
                .isVerified(false)
                .isActive(true)
                .verificationToken(otp)
                .verificationTokenExpiry(LocalDateTime.now().plusMinutes(15))
                .build();
        user = userRepository.save(user);
        
        emailService.sendOtpEmail(user.getEmail(), otp);

        // Find or create company
        Company company = companyRepository.findByName(request.getCompanyName())
                .orElseGet(() -> {
                    Company newCompany = Company.builder()
                            .name(request.getCompanyName())
                            .website(request.getCompanyWebsite())
                            .description(request.getCompanyDescription())
                            .industry(request.getCompanyIndustry())
                            .headquarters(request.getCompanyAddress())
                            .build();
                    return companyRepository.save(newCompany);
                });

        HR hr = HR.builder()
                .user(user)
                .fullName(request.getFullName())
                .mobileNo(request.getMobileNo())
                .designation(request.getDesignation())
                .company(company)
                .isApproved(false)
                .build();
        hrRepository.save(hr);

        auditLogService.log(request.getEmail(), "HR_REGISTERED", "HR", hr.getId(), null, "REGISTERED", null);
        log.info("HR registered: {}", request.getEmail());

        String token = jwtUtils.generateToken(user.getEmail(), user.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole().name())
                .name(hr.getFullName())
                .userId(user.getId())
                .verified(false)
                .message("Registration successful. Please verify your email with the OTP sent to you. Awaiting admin approval.")
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String name = "";
        if (user.getRole() == Role.ROLE_STUDENT && user.getStudent() != null) {
            name = user.getStudent().getFullName();
        } else if (user.getRole() == Role.ROLE_HR && user.getHr() != null) {
            name = user.getHr().getFullName();
        } else if (user.getRole() == Role.ROLE_PLACEMENT_ADMIN || user.getRole() == Role.ROLE_SUPER_ADMIN) {
            name = "Placement Admin";
        }

        String token = jwtUtils.generateToken(user.getEmail(), user.getRole().name());
        String refreshToken = jwtUtils.generateRefreshToken(user.getEmail());

        return AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .email(user.getEmail())
                .role(user.getRole().name())
                .name(name)
                .userId(user.getId())
                .verified(user.isVerified())
                .build();
    }

    @Transactional
    public AuthResponse registerAdmin(AdminRegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        Role userRole = Role.valueOf("ROLE_" + request.getRole());

        String otp = String.format("%06d", new java.util.Random().nextInt(999999));
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(userRole)
                .isVerified(false)
                .isActive(true)
                .verificationToken(otp)
                .verificationTokenExpiry(LocalDateTime.now().plusMinutes(15))
                .build();
        user = userRepository.save(user);

        emailService.sendOtpEmail(user.getEmail(), otp);

        auditLogService.log(request.getEmail(), "ADMIN_REGISTERED", "User", user.getId(), null, "REGISTERED", null);
        log.info("Admin registered: {}", request.getEmail());

        String token = jwtUtils.generateToken(user.getEmail(), user.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole().name())
                .name(request.getFirstName() + " " + request.getLastName())
                .userId(user.getId())
                .verified(false)
                .message("Registration successful. Please verify your email with the OTP sent to you.")
                .build();
    }

    @Transactional
    public String verifyEmail(VerifyEmailRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!request.getOtp().equals(user.getVerificationToken())) {
            throw new BadRequestException("Invalid OTP");
        }

        if (user.getVerificationTokenExpiry() != null && user.getVerificationTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("OTP has expired");
        }

        user.setVerified(true);
        user.setVerificationToken(null);
        user.setVerificationTokenExpiry(null);
        userRepository.save(user);

        auditLogService.log(user.getEmail(), "EMAIL_VERIFIED", "User", user.getId(), "UNVERIFIED", "VERIFIED", null);

        return "Email verified successfully";
    }
}
