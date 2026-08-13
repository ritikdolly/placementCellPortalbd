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
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlacementService {

    private final PlacementRecordRepository placementRecordRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    @Transactional
    public PlacementRecordDTO createPlacementRecord(PlacementRecordCreateRequest request, String adminEmail) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + request.getStudentId()));
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + request.getCompanyId()));

        Job job = null;
        if (request.getJobId() != null) {
            job = jobRepository.findById(request.getJobId()).orElse(null);
        }

        PlacementRecord record = PlacementRecord.builder()
                .student(student)
                .company(company)
                .job(job)
                .jobRole(request.getJobRole())
                .ctc(request.getCtc())
                .placementType(request.getPlacementType())
                .location(request.getLocation())
                .offerStatus(OfferStatus.PENDING)
                .isFinalOffer(request.isFinalOffer())
                .remarks(request.getRemarks())
                .build();

        if (request.getPlacementDate() != null) record.setPlacementDate(LocalDate.parse(request.getPlacementDate()));
        if (request.getJoiningDate() != null) record.setJoiningDate(LocalDate.parse(request.getJoiningDate()));

        // If marked as final offer, update student placement status
        if (request.isFinalOffer()) {
            // Clear any existing final offer for this student
            placementRecordRepository.findByStudentIdAndIsFinalOffer(student.getId(), true)
                    .ifPresent(existing -> {
                        existing.setFinalOffer(false);
                        placementRecordRepository.save(existing);
                    });

            student.setPlacementStatus(PlacementStatus.PLACED);
            studentRepository.save(student);

            record.setOfferStatus(OfferStatus.FINAL);
        }

        record = placementRecordRepository.save(record);

        auditLogService.log(adminEmail, "PLACEMENT_RECORD_CREATED", "PlacementRecord", record.getId(),
                null, request.isFinalOffer() ? "PLACED" : "OFFER_RECEIVED", null);

        // Notify student
        notificationService.notifyUser(student.getUser().getId(),
                "Placement Update",
                request.isFinalOffer() ? "Congratulations! You have been placed at " + company.getName() + " as " + request.getJobRole() :
                        "You have received an offer from " + company.getName(),
                "/student/placement-status");

        return mapToDTO(record);
    }

    @Transactional
    public PlacementRecordDTO markAsFinalOffer(Long recordId, String adminEmail) {
        PlacementRecord record = placementRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Placement record not found: " + recordId));

        // Clear any existing final offer
        placementRecordRepository.findByStudentIdAndIsFinalOffer(record.getStudent().getId(), true)
                .ifPresent(existing -> {
                    existing.setFinalOffer(false);
                    existing.setOfferStatus(OfferStatus.PENDING);
                    placementRecordRepository.save(existing);
                });

        record.setFinalOffer(true);
        record.setOfferStatus(OfferStatus.FINAL);
        placementRecordRepository.save(record);

        // Update student status
        record.getStudent().setPlacementStatus(PlacementStatus.PLACED);
        studentRepository.save(record.getStudent());

        auditLogService.log(adminEmail, "FINAL_OFFER_MARKED", "PlacementRecord", recordId, null, "FINAL", null);

        return mapToDTO(record);
    }

    public List<PlacementRecordDTO> getStudentPlacements(Long studentId) {
        return placementRecordRepository.findByStudentId(studentId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public Page<PlacementRecordDTO> getAllFinalPlacements(Pageable pageable) {
        return placementRecordRepository.findByIsFinalOffer(true, pageable)
                .map(this::mapToDTO);
    }

    public Page<StudentDTO> getPlacedStudents(Pageable pageable) {
        return studentRepository.findByPlacementStatus(PlacementStatus.PLACED, pageable)
                .map(this::mapStudentDTO);
    }

    public Page<StudentDTO> getUnplacedStudents(Pageable pageable) {
        return studentRepository.findByPlacementStatus(PlacementStatus.NOT_PLACED, pageable)
                .map(this::mapStudentDTO);
    }

    // Dashboard Statistics
    public DashboardStatsDTO getDashboardStats() {
        long totalStudents = studentRepository.count();
        long placedStudents = studentRepository.countByPlacementStatus(PlacementStatus.PLACED);
        long unplacedStudents = studentRepository.countByPlacementStatus(PlacementStatus.NOT_PLACED);
        double placementPercentage = totalStudents > 0 ? (placedStudents * 100.0 / totalStudents) : 0;

        long totalCompanies = companyRepository.count();
        long totalJobs = jobRepository.count();
        long publishedJobs = jobRepository.countByStatus(JobStatus.PUBLISHED);
        long pendingJobs = jobRepository.countByStatus(JobStatus.SUBMITTED);

        // Department stats
        List<Object[]> deptTotal = studentRepository.countByDepartment();
        List<Object[]> deptPlaced = studentRepository.countByDepartmentAndPlacementStatus(PlacementStatus.PLACED);
        Map<String, Long> deptPlacedMap = deptPlaced.stream()
                .collect(Collectors.toMap(r -> (String) r[0], r -> (Long) r[1]));

        List<Map<String, Object>> departmentStats = deptTotal.stream().map(row -> {
            String dept = (String) row[0];
            long total = (Long) row[1];
            long placed = deptPlacedMap.getOrDefault(dept, 0L);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("department", dept);
            m.put("total", total);
            m.put("placed", placed);
            m.put("unplaced", total - placed);
            m.put("rate", total > 0 ? Math.round(placed * 10000.0 / total) / 100.0 : 0);
            return m;
        }).collect(Collectors.toList());

        // Company stats
        List<Object[]> companyPlacements = placementRecordRepository.countPlacementsByCompany();
        List<Map<String, Object>> companyStats = companyPlacements.stream().map(row -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("company", row[0]);
            m.put("count", row[1]);
            return m;
        }).collect(Collectors.toList());

        // Branch stats
        List<Object[]> branchTotal = studentRepository.countByBranch();
        List<Object[]> branchPlaced = studentRepository.countByBranchAndPlacementStatus(PlacementStatus.PLACED);
        Map<String, Long> branchPlacedMap = branchPlaced.stream()
                .collect(Collectors.toMap(r -> (String) r[0], r -> (Long) r[1]));

        List<Map<String, Object>> branchStats = branchTotal.stream().map(row -> {
            String branch = (String) row[0];
            long total = (Long) row[1];
            long placed = branchPlacedMap.getOrDefault(branch, 0L);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("branch", branch);
            m.put("total", total);
            m.put("placed", placed);
            m.put("rate", total > 0 ? Math.round(placed * 10000.0 / total) / 100.0 : 0);
            return m;
        }).collect(Collectors.toList());

        return DashboardStatsDTO.builder()
                .totalStudents(totalStudents)
                .placedStudents(placedStudents)
                .unplacedStudents(unplacedStudents)
                .placementPercentage(Math.round(placementPercentage * 100.0) / 100.0)
                .totalCompanies(totalCompanies)
                .totalJobs(totalJobs)
                .publishedJobs(publishedJobs)
                .pendingJobs(pendingJobs)
                .highestPackage(studentRepository.findHighestPackage())
                .averagePackage(studentRepository.findAveragePackage())
                .lowestPackage(studentRepository.findLowestPackage())
                .departmentStats(departmentStats)
                .companyStats(companyStats)
                .branchStats(branchStats)
                .build();
    }

    private PlacementRecordDTO mapToDTO(PlacementRecord r) {
        return PlacementRecordDTO.builder()
                .id(r.getId())
                .studentId(r.getStudent().getId())
                .studentName(r.getStudent().getFullName())
                .registrationNo(r.getStudent().getRegistrationNo())
                .department(r.getStudent().getDepartment())
                .branch(r.getStudent().getBranch())
                .companyId(r.getCompany().getId())
                .companyName(r.getCompany().getName())
                .jobId(r.getJob() != null ? r.getJob().getId() : null)
                .jobRole(r.getJobRole())
                .ctc(r.getCtc())
                .placementType(r.getPlacementType())
                .placementDate(r.getPlacementDate() != null ? r.getPlacementDate().toString() : null)
                .joiningDate(r.getJoiningDate() != null ? r.getJoiningDate().toString() : null)
                .location(r.getLocation())
                .offerStatus(r.getOfferStatus() != null ? r.getOfferStatus().name() : null)
                .isFinalOffer(r.isFinalOffer())
                .remarks(r.getRemarks())
                .createdAt(r.getCreatedAt() != null ? r.getCreatedAt().toString() : null)
                .build();
    }

    private StudentDTO mapStudentDTO(Student s) {
        return StudentDTO.builder()
                .id(s.getId())
                .userId(s.getUser().getId())
                .fullName(s.getFullName())
                .registrationNo(s.getRegistrationNo())
                .email(s.getUser().getEmail())
                .mobileNo(s.getMobileNo())
                .department(s.getDepartment())
                .branch(s.getBranch())
                .school(s.getSchool())
                .program(s.getProgram())
                .batch(s.getBatch())
                .currentSemester(s.getCurrentSemester())
                .graduationYear(s.getGraduationYear())
                .currentCgpa(s.getCurrentCgpa())
                .overallCgpa(s.getOverallCgpa())
                .activeBacklogs(s.getActiveBacklogs())
                .totalBacklogs(s.getTotalBacklogs())
                .resumeUrl(s.getResumeUrl())
                .profileComplete(s.isProfileComplete())
                .placementStatus(s.getPlacementStatus().name())
                .createdAt(s.getCreatedAt() != null ? s.getCreatedAt().toString() : null)
                .build();
    }
}
