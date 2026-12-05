package com.academic.erp.placement.repository;

import com.academic.erp.placement.entity.PlacementStudent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlacementStudentRepository
        extends JpaRepository<PlacementStudent, Long> {

    List<PlacementStudent> findByStudentStudentId(Long studentId);

    List<PlacementStudent> findByPlacementId(Long placementId);

    Optional<PlacementStudent> findByPlacementIdAndStudentStudentId(
            Long placementId, Long studentId);

    boolean existsByPlacementIdAndStudentStudentId(
            Long placementId, Long studentId);
}
