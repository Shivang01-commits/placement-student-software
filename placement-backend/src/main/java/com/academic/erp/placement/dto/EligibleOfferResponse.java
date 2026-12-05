package com.academic.erp.placement.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

// Contains only the information the student needs to see
// about an eligible placement offer.
public record EligibleOfferResponse(
        Long id,
        String organisationName,
        String profile,
        String description,
        Integer intake,
        BigDecimal minimumCgpa,
        OffsetDateTime applicationDeadline
) {
}
