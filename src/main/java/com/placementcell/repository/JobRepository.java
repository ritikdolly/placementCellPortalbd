package com.placementcell.repository;

import com.placementcell.entity.Job;
import com.placementcell.entity.enums.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {
    Page<Job> findByStatus(JobStatus status, Pageable pageable);
    List<Job> findByStatus(JobStatus status);
    Page<Job> findByHrId(Long hrId, Pageable pageable);
    List<Job> findByHrId(Long hrId);
    Page<Job> findByCompanyId(Long companyId, Pageable pageable);
    long countByStatus(JobStatus status);

    @Query("SELECT j FROM Job j WHERE j.status = 'PUBLISHED'")
    List<Job> findAllPublishedJobs();

    @Query("SELECT j.company.name, COUNT(j) FROM Job j WHERE j.status = 'PUBLISHED' GROUP BY j.company.name")
    List<Object[]> countPublishedJobsByCompany();
}
