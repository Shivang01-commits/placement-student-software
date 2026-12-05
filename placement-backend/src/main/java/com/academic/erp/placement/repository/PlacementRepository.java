package com.academic.erp.placement.repository;

import com.academic.erp.placement.entity.Placement;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface PlacementRepository
        extends JpaRepository<Placement, Long> {

    List<Placement> findByStatus(String status);

    // Check for an offer with the same organisation, profile and deadline.
    // Profile comparison ignores case and surrounding whitespace.

    @Query("""
        SELECT COUNT(p) > 0
        FROM Placement p
        WHERE p.organisation.id = :organisationId
          AND LOWER(TRIM(p.profile)) = LOWER(TRIM(:profile))
          AND p.applicationDeadline = :deadline
        """)
    boolean existsDuplicateOfferWithDeadline(
            @Param("organisationId") Long organisationId,
            @Param("profile") String profile,
            @Param("deadline") OffsetDateTime deadline
    );

    @Query("""
        SELECT COUNT(p) > 0
        FROM Placement p
        WHERE p.organisation.id = :organisationId
          AND LOWER(TRIM(p.profile)) = LOWER(TRIM(:profile))
          AND p.applicationDeadline IS NULL
        """)
    boolean existsDuplicateOfferWithoutDeadline(
            @Param("organisationId") Long organisationId,
            @Param("profile") String profile
    );

    @Query("""
        SELECT COUNT(p) > 0
        FROM Placement p
        WHERE p.id <> :placementId
          AND p.organisation.id = :organisationId
          AND LOWER(TRIM(p.profile)) = LOWER(TRIM(:profile))
          AND p.applicationDeadline = :deadline
        """)
    boolean existsDuplicateOfferWithDeadlineExcludingId(
            @Param("placementId") Long placementId,
            @Param("organisationId") Long organisationId,
            @Param("profile") String profile,
            @Param("deadline") OffsetDateTime deadline
    );

    @Query("""
        SELECT COUNT(p) > 0
        FROM Placement p
        WHERE p.id <> :placementId
          AND p.organisation.id = :organisationId
          AND LOWER(TRIM(p.profile)) = LOWER(TRIM(:profile))
          AND p.applicationDeadline IS NULL
        """)
    boolean existsDuplicateOfferWithoutDeadlineExcludingId(
            @Param("placementId") Long placementId,
            @Param("organisationId") Long organisationId,
            @Param("profile") String profile
    );

}
