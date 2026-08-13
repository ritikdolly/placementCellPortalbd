package com.placementcell.entity;

import com.placementcell.entity.enums.EmploymentType;
import com.placementcell.entity.enums.JobStatus;
import com.placementcell.entity.enums.WorkLocationType;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "jobs")
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hr_id", nullable = false)
    private HR hr;

    // Job Information
    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String responsibilities;

    @Column(name = "required_skills", columnDefinition = "TEXT")
    private String requiredSkills;

    @Column(name = "preferred_skills", columnDefinition = "TEXT")
    private String preferredSkills;

    @Column(name = "technology_stack")
    private String technologyStack;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type")
    private EmploymentType employmentType;

    @Column(name = "work_location")
    private String workLocation;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_location_type")
    private WorkLocationType workLocationType;

    @Column(name = "salary_ctc")
    private String salaryCtc;

    @Column(name = "internship_stipend")
    private String internshipStipend;

    @Column(name = "experience_required")
    private String experienceRequired;

    @Column(name = "num_vacancies")
    private Integer numVacancies;

    // Placement Dates
    @Column(name = "application_start_date")
    private LocalDate applicationStartDate;

    @Column(name = "application_deadline")
    private LocalDate applicationDeadline;

    @Column(name = "drive_date")
    private LocalDate driveDate;

    @Column(name = "selection_process", columnDefinition = "TEXT")
    private String selectionProcess;

    @Column(name = "test_date")
    private LocalDate testDate;

    @Column(name = "interview_date")
    private LocalDate interviewDate;

    // JD Upload
    @Column(name = "jd_file_url")
    private String jdFileUrl;

    // Status & Workflow
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobStatus status = JobStatus.DRAFT;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relationships
    @OneToOne(mappedBy = "job", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private JobEligibility eligibility;

    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<JobApplication> applications = new ArrayList<>();
}
