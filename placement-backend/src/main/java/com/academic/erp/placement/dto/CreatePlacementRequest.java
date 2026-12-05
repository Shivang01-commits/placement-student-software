package com.academic.erp.placement.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record CreatePlacementRequest(

        @NotNull(message = "Organisation ID is required")
        Long organisationId,

        @NotBlank(message = "Job profile is required")
        @Size(max = 150)
        String profile,

        @Size(max = 2000)
        String description,

        @NotNull(message = "Intake is required")
        @Min(value = 1, message = "Intake must be at least 1")
        Integer intake,

        @NotNull(message = "Minimum CGPA is required")
        @DecimalMin(value = "0.00")
        @DecimalMax(value = "10.00")
        BigDecimal minimumCgpa,

        OffsetDateTime applicationDeadline,

        // Each entry represents one allowed combination.
        List<@Valid PlacementFilterRequest> filters
) {
}
