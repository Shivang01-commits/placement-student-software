package com.academic.erp.placement.dto;

// Represents one allowed domain-specialisation combination.
public record PlacementFilterResponse(
        Long filterId,
        Long domainId,
        String domainName,
        Long specialisationId,
        String specialisationName
) {
}
