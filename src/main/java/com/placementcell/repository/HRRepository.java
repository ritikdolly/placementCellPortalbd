package com.placementcell.repository;

import com.placementcell.entity.HR;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface HRRepository extends JpaRepository<HR, Long> {
    Optional<HR> findByUserId(Long userId);
    List<HR> findByCompanyId(Long companyId);
    List<HR> findByIsApproved(boolean isApproved);
    long countByIsApproved(boolean isApproved);
}
