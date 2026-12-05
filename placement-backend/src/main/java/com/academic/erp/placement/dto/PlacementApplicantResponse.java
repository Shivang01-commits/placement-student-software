package com.academic.erp.placement.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

// Details of a student who applied for a placement offer.
public record PlacementApplicantResponse(

        Long applicationId,
        Long studentId,
        String rollNumber,
        String firstName,
        String lastName,
        String email,

        String domain,
        String specialisation,

        BigDecimal cgpaAtApplication,
        OffsetDateTime appliedAt,

        String status,
        String about

) {
}
