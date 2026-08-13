package com.placementcell.service;

import com.placementcell.dto.StudentDTO;
import com.placementcell.dto.StudentUpdateRequest;
import com.placementcell.entity.Student;
import com.placementcell.entity.User;
import com.placementcell.exception.ResourceNotFoundException;
import com.placementcell.repository.StudentRepository;
import com.placementcell.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public StudentDTO getProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Student student = studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return mapToDTO(student);
    }

    @Transactional
    public StudentDTO updateProfile(String email, StudentUpdateRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Student student = studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        if (request.getFullName() != null) student.setFullName(request.getFullName());
        if (request.getMobileNo() != null) student.setMobileNo(request.getMobileNo());
        if (request.getDateOfBirth() != null) student.setDateOfBirth(LocalDate.parse(request.getDateOfBirth()));
        if (request.getGender() != null) student.setGender(com.placementcell.entity.enums.Gender.valueOf(request.getGender().toUpperCase()));
        if (request.getAddress() != null) student.setAddress(request.getAddress());
        if (request.getCity() != null) student.setCity(request.getCity());
        if (request.getState() != null) student.setState(request.getState());
        if (request.getPincode() != null) student.setPincode(request.getPincode());
        if (request.getUniversity() != null) student.setUniversity(request.getUniversity());
        if (request.getSchool() != null) student.setSchool(request.getSchool());
        if (request.getDepartment() != null) student.setDepartment(request.getDepartment());
        if (request.getBranch() != null) student.setBranch(request.getBranch());
        if (request.getProgram() != null) student.setProgram(request.getProgram());
        if (request.getBatch() != null) student.setBatch(request.getBatch());
        if (request.getCurrentSemester() != null) student.setCurrentSemester(request.getCurrentSemester());
        if (request.getGraduationYear() != null) student.setGraduationYear(request.getGraduationYear());
        if (request.getCurrentCgpa() != null) student.setCurrentCgpa(request.getCurrentCgpa());
        if (request.getLastSemesterCgpa() != null) student.setLastSemesterCgpa(request.getLastSemesterCgpa());
        if (request.getOverallCgpa() != null) student.setOverallCgpa(request.getOverallCgpa());
        if (request.getOverallPercentage() != null) student.setOverallPercentage(request.getOverallPercentage());
        if (request.getActiveBacklogs() != null) student.setActiveBacklogs(request.getActiveBacklogs());
        if (request.getTotalBacklogs() != null) student.setTotalBacklogs(request.getTotalBacklogs());

        // Mark profile as complete if all required fields are filled
        boolean complete = student.getFullName() != null && student.getDepartment() != null
                && student.getBranch() != null && student.getCurrentCgpa() != null;
        student.setProfileComplete(complete);

        student = studentRepository.save(student);
        return mapToDTO(student);
    }

    public Page<StudentDTO> getAllStudents(Pageable pageable) {
        return studentRepository.findAll(pageable).map(this::mapToDTO);
    }

    public StudentDTO getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
        return mapToDTO(student);
    }

    private StudentDTO mapToDTO(Student s) {
        return StudentDTO.builder()
                .id(s.getId())
                .userId(s.getUser().getId())
                .fullName(s.getFullName())
                .registrationNo(s.getRegistrationNo())
                .email(s.getUser().getEmail())
                .mobileNo(s.getMobileNo())
                .dateOfBirth(s.getDateOfBirth() != null ? s.getDateOfBirth().toString() : null)
                .gender(s.getGender() != null ? s.getGender().name() : null)
                .address(s.getAddress())
                .city(s.getCity())
                .state(s.getState())
                .pincode(s.getPincode())
                .university(s.getUniversity())
                .school(s.getSchool())
                .department(s.getDepartment())
                .branch(s.getBranch())
                .program(s.getProgram())
                .batch(s.getBatch())
                .currentSemester(s.getCurrentSemester())
                .graduationYear(s.getGraduationYear())
                .currentCgpa(s.getCurrentCgpa())
                .lastSemesterCgpa(s.getLastSemesterCgpa())
                .overallCgpa(s.getOverallCgpa())
                .overallPercentage(s.getOverallPercentage())
                .activeBacklogs(s.getActiveBacklogs())
                .totalBacklogs(s.getTotalBacklogs())
                .resumeUrl(s.getResumeUrl())
                .profileComplete(s.isProfileComplete())
                .placementStatus(s.getPlacementStatus().name())
                .createdAt(s.getCreatedAt() != null ? s.getCreatedAt().toString() : null)
                .build();
    }
}
