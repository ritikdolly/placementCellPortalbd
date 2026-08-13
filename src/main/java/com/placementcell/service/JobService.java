package com.placementcell.service;

import com.placementcell.dto.*;
import com.placementcell.entity.*;
import com.placementcell.entity.enums.*;
import com.placementcell.exception.*;
import com.placementcell.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final HRRepository hrRepository;
    private final StudentRepository studentRepository;
    private final JobApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final EligibilityEngine eligibilityEngine;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    @Transactional
    public JobDTO createJob(String hrEmail, JobCreateRequest request) {
        User user = userRepository.findByEmail(hrEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        HR hr = hrRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("HR profile not found"));

        if (!hr.isApproved()) {
            throw new BadRequestException("HR account is not yet approved by Placement Admin");
        }

        Company company = hr.getCompany();

        Job job = Job.builder()
                .company(company)
                .hr(hr)
                .title(request.getTitle())
                .description(request.getDescription())
                .responsibilities(request.getResponsibilities())
                .requiredSkills(request.getRequiredSkills())
                .preferredSkills(request.getPreferredSkills())
                .technologyStack(request.getTechnologyStack())
                .salaryCtc(request.getSalaryCtc())
                .internshipStipend(request.getInternshipStipend())
                .experienceRequired(request.getExperienceRequired())
                .numVacancies(request.getNumVacancies())
                .selectionProcess(request.getSelectionProcess())
                .status(JobStatus.DRAFT)
                .build();

        if (request.getEmploymentType() != null) {
            job.setEmploymentType(EmploymentType.valueOf(request.getEmploymentType()));
        }
        if (request.getWorkLocationType() != null) {
            job.setWorkLocationType(WorkLocationType.valueOf(request.getWorkLocationType()));
        }
        job.setWorkLocation(request.getWorkLocation());
        if (request.getApplicationStartDate() != null) job.setApplicationStartDate(LocalDate.parse(request.getApplicationStartDate()));
        if (request.getApplicationDeadline() != null) job.setApplicationDeadline(LocalDate.parse(request.getApplicationDeadline()));
        if (request.getDriveDate() != null) job.setDriveDate(LocalDate.parse(request.getDriveDate()));
        if (request.getTestDate() != null) job.setTestDate(LocalDate.parse(request.getTestDate()));
        if (request.getInterviewDate() != null) job.setInterviewDate(LocalDate.parse(request.getInterviewDate()));

        job = jobRepository.save(job);

        // Save eligibility criteria
        if (request.getEligibility() != null) {
            JobEligibilityDTO eDto = request.getEligibility();
            JobEligibility eligibility = JobEligibility.builder()
                    .job(job)
                    .eligibleSchools(eDto.getEligibleSchools())
                    .eligibleDepartments(eDto.getEligibleDepartments())
                    .eligibleBranches(eDto.getEligibleBranches())
                    .eligiblePrograms(eDto.getEligiblePrograms())
                    .eligibleSemesters(eDto.getEligibleSemesters())
                    .eligibleBatches(eDto.getEligibleBatches())
                    .eligibleGraduationYear(eDto.getEligibleGraduationYear())
                    .minCgpa(eDto.getMinCgpa())
                    .minPercentage(eDto.getMinPercentage())
                    .maxActiveBacklogs(eDto.getMaxActiveBacklogs())
                    .maxTotalBacklogs(eDto.getMaxTotalBacklogs())
                    .requiredSkills(eDto.getRequiredSkills())
                    .otherRequirements(eDto.getOtherRequirements())
                    .programSpecificEligibility(eDto.getProgramSpecificEligibility())
                    .build();
            job.setEligibility(eligibility);
            job = jobRepository.save(job);
        }

        auditLogService.log(hrEmail, "JOB_CREATED", "Job", job.getId(), null, JobStatus.DRAFT.name(), null);

        return mapToJobDTO(job, null);
    }

    @Transactional
    public JobDTO submitJob(String hrEmail, Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));
        validateHROwnership(hrEmail, job);

        if (job.getStatus() != JobStatus.DRAFT && job.getStatus() != JobStatus.MODIFICATION_REQUIRED) {
            throw new BadRequestException("Job can only be submitted from DRAFT or MODIFICATION_REQUIRED status");
        }

        String prev = job.getStatus().name();
        job.setStatus(JobStatus.SUBMITTED);
        jobRepository.save(job);

        auditLogService.log(hrEmail, "JOB_SUBMITTED", "Job", jobId, prev, JobStatus.SUBMITTED.name(), null);

        // Notify admin
        notificationService.notifyAdmins("New Job Submitted", "Job '" + job.getTitle() + "' submitted by " + hrEmail + " for review.", "/admin/jobs/pending");

        return mapToJobDTO(job, null);
    }

    // Admin actions
    @Transactional
    public JobDTO approveJob(String adminEmail, Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));

        String prev = job.getStatus().name();
        job.setStatus(JobStatus.APPROVED);
        jobRepository.save(job);

        auditLogService.log(adminEmail, "JOB_APPROVED", "Job", jobId, prev, JobStatus.APPROVED.name(), null);

        // Notify HR
        notificationService.notifyUser(job.getHr().getUser().getId(),
                "Job Approved", "Your job '" + job.getTitle() + "' has been approved.", "/hr/jobs/" + jobId);

        return mapToJobDTO(job, null);
    }

    @Transactional
    public JobDTO rejectJob(String adminEmail, Long jobId, String remarks) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));

        String prev = job.getStatus().name();
        job.setStatus(JobStatus.REJECTED);
        job.setRemarks(remarks);
        jobRepository.save(job);

        auditLogService.log(adminEmail, "JOB_REJECTED", "Job", jobId, prev, JobStatus.REJECTED.name(), remarks);

        notificationService.notifyUser(job.getHr().getUser().getId(),
                "Job Rejected", "Your job '" + job.getTitle() + "' was rejected. Reason: " + remarks, "/hr/jobs/" + jobId);

        return mapToJobDTO(job, null);
    }

    @Transactional
    public JobDTO requestModification(String adminEmail, Long jobId, String remarks) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));

        String prev = job.getStatus().name();
        job.setStatus(JobStatus.MODIFICATION_REQUIRED);
        job.setRemarks(remarks);
        jobRepository.save(job);

        auditLogService.log(adminEmail, "JOB_MODIFICATION_REQUESTED", "Job", jobId, prev, JobStatus.MODIFICATION_REQUIRED.name(), remarks);

        notificationService.notifyUser(job.getHr().getUser().getId(),
                "Job Modification Required", "Your job '" + job.getTitle() + "' requires modification: " + remarks, "/hr/jobs/" + jobId + "/edit");

        return mapToJobDTO(job, null);
    }

    @Transactional
    public JobDTO publishJob(String adminEmail, Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));

        if (job.getStatus() != JobStatus.APPROVED) {
            throw new BadRequestException("Only APPROVED jobs can be published");
        }

        String prev = job.getStatus().name();
        job.setStatus(JobStatus.PUBLISHED);
        jobRepository.save(job);

        auditLogService.log(adminEmail, "JOB_PUBLISHED", "Job", jobId, prev, JobStatus.PUBLISHED.name(), null);

        return mapToJobDTO(job, null);
    }

    @Transactional
    public JobDTO closeJob(String adminEmail, Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));

        String prev = job.getStatus().name();
        job.setStatus(JobStatus.CLOSED);
        jobRepository.save(job);

        auditLogService.log(adminEmail, "JOB_CLOSED", "Job", jobId, prev, JobStatus.CLOSED.name(), null);

        return mapToJobDTO(job, null);
    }

    /**
     * Get published jobs visible to a specific student, filtered by eligibility.
     */
    public List<JobDTO> getEligibleJobsForStudent(String studentEmail) {
        User user = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Student student = studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        List<Job> publishedJobs = jobRepository.findByStatus(JobStatus.PUBLISHED);

        return publishedJobs.stream()
                .map(job -> {
                    EligibilityEngine.EligibilityResult result = eligibilityEngine.evaluate(student, job.getEligibility());
                    JobDTO dto = mapToJobDTO(job, student);
                    dto.setIsEligible(result.isEligible());
                    dto.setEligibilityReasons(result.getReasons());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public JobDTO getJobDetails(Long jobId, Student student) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));

        JobDTO dto = mapToJobDTO(job, student);

        if (student != null) {
            EligibilityEngine.EligibilityResult result = eligibilityEngine.evaluate(student, job.getEligibility());
            dto.setIsEligible(result.isEligible());
            dto.setEligibilityReasons(result.getReasons());
        }

        return dto;
    }

    public Page<JobDTO> getJobsByHR(String hrEmail, Pageable pageable) {
        User user = userRepository.findByEmail(hrEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        HR hr = hrRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("HR profile not found"));

        return jobRepository.findByHrId(hr.getId(), pageable)
                .map(job -> mapToJobDTO(job, null));
    }

    public Page<JobDTO> getJobsByStatus(JobStatus status, Pageable pageable) {
        return jobRepository.findByStatus(status, pageable)
                .map(job -> mapToJobDTO(job, null));
    }

    public Page<JobDTO> getAllJobs(Pageable pageable) {
        return jobRepository.findAll(pageable)
                .map(job -> mapToJobDTO(job, null));
    }

    // Application logic
    @Transactional
    public JobApplicationDTO applyForJob(String studentEmail, Long jobId) {
        User user = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Student student = studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));

        // Validation 1: Job must be published
        if (job.getStatus() != JobStatus.PUBLISHED) {
            throw new BadRequestException("This job is not currently accepting applications");
        }

        // Validation 2: Check deadline
        if (job.getApplicationDeadline() != null && LocalDate.now().isAfter(job.getApplicationDeadline())) {
            throw new BadRequestException("Application deadline has passed");
        }

        // Validation 3: Check eligibility
        EligibilityEngine.EligibilityResult eligibility = eligibilityEngine.evaluate(student, job.getEligibility());
        if (!eligibility.isEligible()) {
            throw new BadRequestException("Not eligible for this job: " + String.join("; ", eligibility.getReasons()));
        }

        // Validation 4: Duplicate check
        if (applicationRepository.existsByStudentIdAndJobId(student.getId(), jobId)) {
            throw new DuplicateResourceException("You have already applied for this job");
        }

        JobApplication application = JobApplication.builder()
                .student(student)
                .job(job)
                .resumeUrl(student.getResumeUrl())
                .status(ApplicationStatus.APPLIED)
                .build();

        application = applicationRepository.save(application);

        auditLogService.log(studentEmail, "JOB_APPLICATION_SUBMITTED", "JobApplication", application.getId(), null, ApplicationStatus.APPLIED.name(), null);

        // Notify HR
        notificationService.notifyUser(job.getHr().getUser().getId(),
                "New Application", student.getFullName() + " applied for '" + job.getTitle() + "'", "/hr/applications");

        return mapToApplicationDTO(application);
    }

    @Transactional
    public JobApplicationDTO updateApplicationStatus(Long applicationId, String status, String feedback, String updatedBy) {
        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + applicationId));

        String prev = application.getStatus().name();
        application.setStatus(ApplicationStatus.valueOf(status));
        application.setFeedback(feedback);
        applicationRepository.save(application);

        auditLogService.log(updatedBy, "APPLICATION_STATUS_UPDATED", "JobApplication", applicationId, prev, status, feedback);

        // Notify student
        notificationService.notifyUser(application.getStudent().getUser().getId(),
                "Application Update", "Your application for '" + application.getJob().getTitle() + "' status updated to: " + status,
                "/student/applications/" + applicationId);

        return mapToApplicationDTO(application);
    }

    public Page<JobApplicationDTO> getApplicationsByStudent(String studentEmail, Pageable pageable) {
        User user = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Student student = studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        return applicationRepository.findByStudentId(student.getId(), pageable)
                .map(this::mapToApplicationDTO);
    }

    public Page<JobApplicationDTO> getApplicationsByJob(Long jobId, Pageable pageable) {
        return applicationRepository.findByJobId(jobId, pageable)
                .map(this::mapToApplicationDTO);
    }

    // Mappers
    public JobDTO mapToJobDTO(Job job, Student student) {
        JobDTO dto = JobDTO.builder()
                .id(job.getId())
                .companyName(job.getCompany().getName())
                .companyLogo(job.getCompany().getLogoUrl())
                .companyWebsite(job.getCompany().getWebsite())
                .companyId(job.getCompany().getId())
                .hrId(job.getHr().getId())
                .hrName(job.getHr().getFullName())
                .title(job.getTitle())
                .description(job.getDescription())
                .responsibilities(job.getResponsibilities())
                .requiredSkills(job.getRequiredSkills())
                .preferredSkills(job.getPreferredSkills())
                .technologyStack(job.getTechnologyStack())
                .employmentType(job.getEmploymentType() != null ? job.getEmploymentType().name() : null)
                .workLocation(job.getWorkLocation())
                .workLocationType(job.getWorkLocationType() != null ? job.getWorkLocationType().name() : null)
                .salaryCtc(job.getSalaryCtc())
                .internshipStipend(job.getInternshipStipend())
                .experienceRequired(job.getExperienceRequired())
                .numVacancies(job.getNumVacancies())
                .applicationStartDate(job.getApplicationStartDate() != null ? job.getApplicationStartDate().toString() : null)
                .applicationDeadline(job.getApplicationDeadline() != null ? job.getApplicationDeadline().toString() : null)
                .driveDate(job.getDriveDate() != null ? job.getDriveDate().toString() : null)
                .selectionProcess(job.getSelectionProcess())
                .testDate(job.getTestDate() != null ? job.getTestDate().toString() : null)
                .interviewDate(job.getInterviewDate() != null ? job.getInterviewDate().toString() : null)
                .jdFileUrl(job.getJdFileUrl())
                .status(job.getStatus().name())
                .remarks(job.getRemarks())
                .createdAt(job.getCreatedAt() != null ? job.getCreatedAt().toString() : null)
                .applicationCount((long) job.getApplications().size())
                .build();

        // Add eligibility DTO
        if (job.getEligibility() != null) {
            JobEligibility e = job.getEligibility();
            dto.setEligibility(JobEligibilityDTO.builder()
                    .eligibleSchools(e.getEligibleSchools())
                    .eligibleDepartments(e.getEligibleDepartments())
                    .eligibleBranches(e.getEligibleBranches())
                    .eligiblePrograms(e.getEligiblePrograms())
                    .eligibleSemesters(e.getEligibleSemesters())
                    .eligibleBatches(e.getEligibleBatches())
                    .eligibleGraduationYear(e.getEligibleGraduationYear())
                    .minCgpa(e.getMinCgpa())
                    .minPercentage(e.getMinPercentage())
                    .maxActiveBacklogs(e.getMaxActiveBacklogs())
                    .maxTotalBacklogs(e.getMaxTotalBacklogs())
                    .requiredSkills(e.getRequiredSkills())
                    .otherRequirements(e.getOtherRequirements())
                    .programSpecificEligibility(e.getProgramSpecificEligibility())
                    .build());
        }

        return dto;
    }

    private JobApplicationDTO mapToApplicationDTO(JobApplication app) {
        return JobApplicationDTO.builder()
                .id(app.getId())
                .studentId(app.getStudent().getId())
                .studentName(app.getStudent().getFullName())
                .registrationNo(app.getStudent().getRegistrationNo())
                .department(app.getStudent().getDepartment())
                .branch(app.getStudent().getBranch())
                .cgpa(app.getStudent().getCurrentCgpa())
                .jobId(app.getJob().getId())
                .jobTitle(app.getJob().getTitle())
                .companyName(app.getJob().getCompany().getName())
                .resumeUrl(app.getResumeUrl())
                .status(app.getStatus().name())
                .feedback(app.getFeedback())
                .appliedAt(app.getAppliedAt() != null ? app.getAppliedAt().toString() : null)
                .updatedAt(app.getUpdatedAt() != null ? app.getUpdatedAt().toString() : null)
                .build();
    }

    private void validateHROwnership(String hrEmail, Job job) {
        User user = userRepository.findByEmail(hrEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        HR hr = hrRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("HR profile not found"));
        if (!job.getHr().getId().equals(hr.getId())) {
            throw new BadRequestException("You do not own this job posting");
        }
    }
}
