package com.placementcell.controller;

import com.placementcell.dto.*;
import com.placementcell.entity.enums.JobStatus;
import com.placementcell.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final StudentService studentService;
    private final JobService jobService;
    private final PlacementService placementService;

    // ── Dashboard ──
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardStatsDTO>> getDashboard() {
        DashboardStatsDTO stats = placementService.getDashboardStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    // ── Student Management ──
    @GetMapping("/students")
    public ResponseEntity<ApiResponse<Page<StudentDTO>>> getAllStudents(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(studentService.getAllStudents(pageable)));
    }

    @GetMapping("/students/{id}")
    public ResponseEntity<ApiResponse<StudentDTO>> getStudent(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(studentService.getStudentById(id)));
    }

    @GetMapping("/students/placed")
    public ResponseEntity<ApiResponse<Page<StudentDTO>>> getPlacedStudents(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(placementService.getPlacedStudents(pageable)));
    }

    @GetMapping("/students/unplaced")
    public ResponseEntity<ApiResponse<Page<StudentDTO>>> getUnplacedStudents(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(placementService.getUnplacedStudents(pageable)));
    }

    // ── Job Management ──
    @GetMapping("/jobs")
    public ResponseEntity<ApiResponse<Page<JobDTO>>> getAllJobs(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(jobService.getAllJobs(pageable)));
    }

    @GetMapping("/jobs/pending")
    public ResponseEntity<ApiResponse<Page<JobDTO>>> getPendingJobs(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(jobService.getJobsByStatus(JobStatus.SUBMITTED, pageable)));
    }

    @GetMapping("/jobs/{id}")
    public ResponseEntity<ApiResponse<JobDTO>> getJobDetails(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(jobService.getJobDetails(id, null)));
    }

    @PutMapping("/jobs/{id}/approve")
    public ResponseEntity<ApiResponse<JobDTO>> approveJob(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        JobDTO job = jobService.approveJob(userDetails.getUsername(), id);
        return ResponseEntity.ok(ApiResponse.success("Job approved", job));
    }

    @PutMapping("/jobs/{id}/reject")
    public ResponseEntity<ApiResponse<JobDTO>> rejectJob(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        JobDTO job = jobService.rejectJob(userDetails.getUsername(), id, body.get("remarks"));
        return ResponseEntity.ok(ApiResponse.success("Job rejected", job));
    }

    @PutMapping("/jobs/{id}/request-modification")
    public ResponseEntity<ApiResponse<JobDTO>> requestModification(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        JobDTO job = jobService.requestModification(userDetails.getUsername(), id, body.get("remarks"));
        return ResponseEntity.ok(ApiResponse.success("Modification requested", job));
    }

    @PutMapping("/jobs/{id}/publish")
    public ResponseEntity<ApiResponse<JobDTO>> publishJob(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        JobDTO job = jobService.publishJob(userDetails.getUsername(), id);
        return ResponseEntity.ok(ApiResponse.success("Job published", job));
    }

    @PutMapping("/jobs/{id}/close")
    public ResponseEntity<ApiResponse<JobDTO>> closeJob(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        JobDTO job = jobService.closeJob(userDetails.getUsername(), id);
        return ResponseEntity.ok(ApiResponse.success("Job closed", job));
    }

    // ── Application Management ──
    @GetMapping("/jobs/{id}/applications")
    public ResponseEntity<ApiResponse<Page<JobApplicationDTO>>> getJobApplications(
            @PathVariable Long id,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(jobService.getApplicationsByJob(id, pageable)));
    }

    @PutMapping("/applications/{id}/status")
    public ResponseEntity<ApiResponse<JobApplicationDTO>> updateApplicationStatus(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String feedback) {
        JobApplicationDTO app = jobService.updateApplicationStatus(id, status, feedback, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Status updated", app));
    }

    // ── Placement Management ──
    @GetMapping("/placements")
    public ResponseEntity<ApiResponse<Page<PlacementRecordDTO>>> getAllPlacements(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(placementService.getAllFinalPlacements(pageable)));
    }

    @PostMapping("/placements")
    public ResponseEntity<ApiResponse<PlacementRecordDTO>> createPlacement(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody PlacementRecordCreateRequest request) {
        PlacementRecordDTO record = placementService.createPlacementRecord(request, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Placement record created", record));
    }

    @PutMapping("/placements/{id}/mark-final")
    public ResponseEntity<ApiResponse<PlacementRecordDTO>> markFinalOffer(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        PlacementRecordDTO record = placementService.markAsFinalOffer(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Marked as final offer", record));
    }
}
