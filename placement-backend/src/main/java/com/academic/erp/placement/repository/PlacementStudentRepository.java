package com.academic.erp.placement.repository;

import com.academic.erp.placement.entity.PlacementStudent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    // Fetch applications together with their placement and organisation.
    // This avoids additional database queries when building the response.
    @Query("""
            SELECT ps
            FROM PlacementStudent ps
            JOIN FETCH ps.placement p
            JOIN FETCH p.organisation
            WHERE ps.student.studentId = :studentId
            ORDER BY ps.appliedAt DESC
            """)
    List<PlacementStudent> findApplicationHistory(
            @Param("studentId") Long studentId);

    @Query("""
    SELECT ps
    FROM PlacementStudent ps
    JOIN FETCH ps.student s
    LEFT JOIN FETCH s.domain
    LEFT JOIN FETCH s.specialisation
    WHERE ps.placement.id = :placementId
    ORDER BY ps.appliedAt DESC
    """)
    List<PlacementStudent> findApplicantsByPlacementId(
            @Param("placementId") Long placementId
    );

}
