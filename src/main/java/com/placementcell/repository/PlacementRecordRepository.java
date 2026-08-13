package com.placementcell.repository;

import com.placementcell.entity.PlacementRecord;
import com.placementcell.entity.enums.OfferStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlacementRecordRepository extends JpaRepository<PlacementRecord, Long> {
    List<PlacementRecord> findByStudentId(Long studentId);
    Optional<PlacementRecord> findByStudentIdAndIsFinalOffer(Long studentId, boolean isFinalOffer);
    Page<PlacementRecord> findByIsFinalOffer(boolean isFinalOffer, Pageable pageable);
    List<PlacementRecord> findByIsFinalOffer(boolean isFinalOffer);
    long countByIsFinalOffer(boolean isFinalOffer);

    @Query("SELECT pr.company.name, COUNT(pr) FROM PlacementRecord pr WHERE pr.isFinalOffer = true GROUP BY pr.company.name")
    List<Object[]> countPlacementsByCompany();

    @Query("SELECT pr.student.department, COUNT(pr) FROM PlacementRecord pr WHERE pr.isFinalOffer = true GROUP BY pr.student.department")
    List<Object[]> countPlacementsByDepartment();

    @Query("SELECT pr.student.branch, COUNT(pr) FROM PlacementRecord pr WHERE pr.isFinalOffer = true GROUP BY pr.student.branch")
    List<Object[]> countPlacementsByBranch();
}
