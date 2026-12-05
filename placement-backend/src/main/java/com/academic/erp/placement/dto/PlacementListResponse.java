package com.academic.erp.placement.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

// Complete placement information shown to an admin.
public record PlacementListResponse(
        Long id,
        Long organisationId,
        String organisationName,
        String profile,
        String description,
        Integer intake,
        BigDecimal minimumCgpa,
        String status,
        OffsetDateTime applicationDeadline,
        OffsetDateTime createdAt,
        List<PlacementFilterResponse> filters
) {
}
