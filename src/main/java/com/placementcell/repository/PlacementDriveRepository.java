package com.placementcell.repository;

import com.placementcell.entity.PlacementDrive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlacementDriveRepository extends JpaRepository<PlacementDrive, Long> {
    Page<PlacementDrive> findByIsActiveTrue(Pageable pageable);
    List<PlacementDrive> findByCompanyId(Long companyId);
}
