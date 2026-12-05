package com.academic.erp.placement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// Request body used when an admin changes a placement's status.
public record UpdatePlacementStatusRequest(

        @NotBlank(message = "Status is required")
        @Pattern(
                regexp = "DRAFT|OPEN|CLOSED",
                flags = Pattern.Flag.CASE_INSENSITIVE,
                message = "Status must be DRAFT, OPEN, or CLOSED"
        )
        String status

) {
}
