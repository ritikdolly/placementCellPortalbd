package com.placementcell.entity;

import com.placementcell.entity.enums.Gender;
import com.placementcell.entity.enums.PlacementStatus;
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
@Table(name = "students")
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    // Personal Information
    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "registration_no", nullable = false, unique = true)
    private String registrationNo;

    @Column(name = "mobile_no")
    private String mobileNo;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private String address;
    private String city;
    private String state;
    private String pincode;

    // Academic Information
    private String university;
    private String school;
    private String department;
    private String branch;
    private String program;
    private String batch;

    @Column(name = "current_semester")
    private Integer currentSemester;

    @Column(name = "graduation_year")
    private Integer graduationYear;

    @Column(name = "current_cgpa")
    private Double currentCgpa;

    @Column(name = "last_semester_cgpa")
    private Double lastSemesterCgpa;

    @Column(name = "overall_cgpa")
    private Double overallCgpa;

    @Column(name = "overall_percentage")
    private Double overallPercentage;

    @Column(name = "active_backlogs")
    private Integer activeBacklogs = 0;

    @Column(name = "total_backlogs")
    private Integer totalBacklogs = 0;

    // Documents
    @Column(name = "resume_url")
    private String resumeUrl;

    @Column(name = "profile_complete")
    private boolean profileComplete = false;

    // Placement
    @Enumerated(EnumType.STRING)
    @Column(name = "placement_status")
    private PlacementStatus placementStatus = PlacementStatus.NOT_PLACED;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relationships
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<JobApplication> applications = new ArrayList<>();

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<PlacementRecord> placementRecords = new ArrayList<>();
}
