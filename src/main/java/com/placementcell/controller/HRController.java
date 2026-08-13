package com.placementcell.controller;

import com.placementcell.dto.*;
import com.placementcell.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/hr")
@RequiredArgsConstructor
public class HRController {

    private final JobService jobService;

    @PostMapping("/jobs")
    public ResponseEntity<ApiResponse<JobDTO>> createJob(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody JobCreateRequest request) {
        JobDTO job = jobService.createJob(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Job created successfully", job));
    }

    @GetMapping("/jobs")
    public ResponseEntity<ApiResponse<Page<JobDTO>>> getMyJobs(
            @AuthenticationPrincipal UserDetails userDetails,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<JobDTO> jobs = jobService.getJobsByHR(userDetails.getUsername(), pageable);
        return ResponseEntity.ok(ApiResponse.success(jobs));
    }

    @GetMapping("/jobs/{id}")
    public ResponseEntity<ApiResponse<JobDTO>> getJobDetails(@PathVariable Long id) {
        JobDTO job = jobService.getJobDetails(id, null);
        return ResponseEntity.ok(ApiResponse.success(job));
    }

    @PutMapping("/jobs/{id}/submit")
    public ResponseEntity<ApiResponse<JobDTO>> submitJob(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        JobDTO job = jobService.submitJob(userDetails.getUsername(), id);
        return ResponseEntity.ok(ApiResponse.success("Job submitted for review", job));
    }

    @GetMapping("/jobs/{id}/applications")
    public ResponseEntity<ApiResponse<Page<JobApplicationDTO>>> getJobApplications(
            @PathVariable Long id,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<JobApplicationDTO> applications = jobService.getApplicationsByJob(id, pageable);
        return ResponseEntity.ok(ApiResponse.success(applications));
    }

    @PutMapping("/applications/{id}/status")
    public ResponseEntity<ApiResponse<JobApplicationDTO>> updateApplicationStatus(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String feedback) {
        JobApplicationDTO application = jobService.updateApplicationStatus(id, status, feedback, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Application status updated", application));
    }
}
