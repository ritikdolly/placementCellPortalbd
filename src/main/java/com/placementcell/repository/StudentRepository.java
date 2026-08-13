package com.placementcell.repository;

import com.placementcell.entity.Student;
import com.placementcell.entity.enums.PlacementStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {
    Optional<Student> findByUserId(Long userId);
    Optional<Student> findByRegistrationNo(String registrationNo);
    boolean existsByRegistrationNo(String registrationNo);

    Page<Student> findByPlacementStatus(PlacementStatus status, Pageable pageable);
    List<Student> findByPlacementStatus(PlacementStatus status);

    long countByPlacementStatus(PlacementStatus status);

    @Query("SELECT s.department, COUNT(s) FROM Student s GROUP BY s.department")
    List<Object[]> countByDepartment();

    @Query("SELECT s.department, COUNT(s) FROM Student s WHERE s.placementStatus = :status GROUP BY s.department")
    List<Object[]> countByDepartmentAndPlacementStatus(@Param("status") PlacementStatus status);

    @Query("SELECT s.branch, COUNT(s) FROM Student s GROUP BY s.branch")
    List<Object[]> countByBranch();

    @Query("SELECT s.branch, COUNT(s) FROM Student s WHERE s.placementStatus = :status GROUP BY s.branch")
    List<Object[]> countByBranchAndPlacementStatus(@Param("status") PlacementStatus status);

    @Query("SELECT AVG(CAST(REPLACE(REPLACE(pr.ctc, '₹', ''), ',', '') AS double)) FROM PlacementRecord pr WHERE pr.isFinalOffer = true")
    Double findAveragePackage();

    @Query("SELECT MAX(CAST(REPLACE(REPLACE(pr.ctc, '₹', ''), ',', '') AS double)) FROM PlacementRecord pr WHERE pr.isFinalOffer = true")
    Double findHighestPackage();

    @Query("SELECT MIN(CAST(REPLACE(REPLACE(pr.ctc, '₹', ''), ',', '') AS double)) FROM PlacementRecord pr WHERE pr.isFinalOffer = true")
    Double findLowestPackage();
}
