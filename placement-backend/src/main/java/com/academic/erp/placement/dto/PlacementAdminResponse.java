package com.academic.erp.placement.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PlacementAdminResponse(
        Long id,
        Long organisationId,
        String organisationName,
        String profile,
        String description,
        Integer intake,
        BigDecimal minimumCgpa,
        String status,
        OffsetDateTime applicationDeadline,
        OffsetDateTime createdAt
) {
}
