package com.placementcell.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "job_eligibility")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class JobEligibility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false, unique = true)
    private Job job;

    /**
     * Comma-separated list of eligible schools.
     * Example: "School of Engineering,School of Sciences"
     */
    @Column(name = "eligible_schools", columnDefinition = "TEXT")
    private String eligibleSchools;

    /**
     * Comma-separated list of eligible departments.
     * Example: "Computer Science,Information Technology"
     */
    @Column(name = "eligible_departments", columnDefinition = "TEXT")
    private String eligibleDepartments;

    /**
     * Comma-separated list of eligible branches.
     * Example: "CSE,CSE-AIML,CSE-DS,IT"
     */
    @Column(name = "eligible_branches", columnDefinition = "TEXT")
    private String eligibleBranches;

    /**
     * Comma-separated list of eligible programs.
     */
    @Column(name = "eligible_programs", columnDefinition = "TEXT")
    private String eligiblePrograms;

    /**
     * Comma-separated eligible semesters.
     * Example: "7,8"
     */
    @Column(name = "eligible_semesters")
    private String eligibleSemesters;

    /**
     * Comma-separated batches.
     * Example: "2022-2026,2023-2027"
     */
    @Column(name = "eligible_batches")
    private String eligibleBatches;

    @Column(name = "eligible_graduation_year")
    private Integer eligibleGraduationYear;

    @Column(name = "min_cgpa")
    private Double minCgpa;

    @Column(name = "min_percentage")
    private Double minPercentage;

    @Column(name = "max_active_backlogs")
    private Integer maxActiveBacklogs;

    @Column(name = "max_total_backlogs")
    private Integer maxTotalBacklogs;

    @Column(name = "required_skills", columnDefinition = "TEXT")
    private String requiredSkills;

    @Column(name = "other_requirements", columnDefinition = "TEXT")
    private String otherRequirements;

    /**
     * JSON string defining specific Program + Semester combinations.
     * Example: [{"program": "MCA", "semesters": [3, 4]}, {"program": "B.Tech", "semesters": [7, 8]}]
     */
    @Column(name = "program_specific_eligibility", columnDefinition = "TEXT")
    private String programSpecificEligibility;
}
