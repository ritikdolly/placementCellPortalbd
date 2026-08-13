package com.placementcell.controller;

import com.placementcell.dto.*;
import com.placementcell.service.JobService;
import com.placementcell.service.PlacementService;
import com.placementcell.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;
    private final JobService jobService;
    private final PlacementService placementService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<StudentDTO>> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        StudentDTO profile = studentService.getProfile(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<StudentDTO>> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody StudentUpdateRequest request) {
        StudentDTO profile = studentService.updateProfile(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated", profile));
    }

    @GetMapping("/jobs")
    public ResponseEntity<ApiResponse<List<JobDTO>>> getEligibleJobs(@AuthenticationPrincipal UserDetails userDetails) {
        List<JobDTO> jobs = jobService.getEligibleJobsForStudent(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(jobs));
    }

    @GetMapping("/jobs/{id}")
    public ResponseEntity<ApiResponse<JobDTO>> getJobDetails(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        // Get student for eligibility check
        com.placementcell.entity.User user = null; // Will be resolved in service
        JobDTO job = jobService.getJobDetails(id, null);
        return ResponseEntity.ok(ApiResponse.success(job));
    }

    @PostMapping("/jobs/{id}/apply")
    public ResponseEntity<ApiResponse<JobApplicationDTO>> applyForJob(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        JobApplicationDTO application = jobService.applyForJob(userDetails.getUsername(), id);
        return ResponseEntity.ok(ApiResponse.success("Application submitted successfully", application));
    }

    @GetMapping("/applications")
    public ResponseEntity<ApiResponse<Page<JobApplicationDTO>>> getApplications(
            @AuthenticationPrincipal UserDetails userDetails,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<JobApplicationDTO> applications = jobService.getApplicationsByStudent(userDetails.getUsername(), pageable);
        return ResponseEntity.ok(ApiResponse.success(applications));
    }

    @GetMapping("/placement-status")
    public ResponseEntity<ApiResponse<List<PlacementRecordDTO>>> getPlacementStatus(
            @AuthenticationPrincipal UserDetails userDetails) {
        StudentDTO profile = studentService.getProfile(userDetails.getUsername());
        List<PlacementRecordDTO> records = placementService.getStudentPlacements(profile.getId());
        return ResponseEntity.ok(ApiResponse.success(records));
    }
}
