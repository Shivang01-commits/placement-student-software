package com.academic.erp.placement.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

// Information displayed in the student's application history.
public record StudentApplicationHistoryResponse(
        Long applicationId,
        Long placementId,
        String organisationName,
        String profile,
        OffsetDateTime appliedAt,
        String status,
        BigDecimal cgpaAtApplication
) {
}
