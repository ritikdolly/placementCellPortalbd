package com.placementcell.repository;

import com.placementcell.entity.JobApplication;
import com.placementcell.entity.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    boolean existsByStudentIdAndJobId(Long studentId, Long jobId);
    Optional<JobApplication> findByStudentIdAndJobId(Long studentId, Long jobId);
    Page<JobApplication> findByStudentId(Long studentId, Pageable pageable);
    List<JobApplication> findByStudentId(Long studentId);
    Page<JobApplication> findByJobId(Long jobId, Pageable pageable);
    List<JobApplication> findByJobId(Long jobId);
    long countByStudentId(Long studentId);
    long countByStudentIdAndStatus(Long studentId, ApplicationStatus status);
    long countByJobId(Long jobId);
}
