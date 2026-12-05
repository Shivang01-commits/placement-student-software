package com.academic.erp.placement.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

// Information returned after a successful placement application.
public record PlacementApplicationResponse(
        Long applicationId,
        Long placementId,
        Long studentId,
        String status,
        BigDecimal cgpaAtApplication,
        OffsetDateTime appliedAt
) {
}
