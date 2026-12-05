package com.academic.erp.placement.dto;

// One allowed domain-specialisation combination.
public record PlacementFilterRequest(
        Long domainId,
        Long specialisationId
) {
}
