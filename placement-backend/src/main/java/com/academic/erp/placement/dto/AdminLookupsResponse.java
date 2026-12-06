package com.academic.erp.placement.dto;

import java.util.List;

public record AdminLookupsResponse(
        List<OrganisationOption> organisations,
        List<DomainOption> domains,
        List<SpecialisationOption> specialisations
) {
    public record OrganisationOption(
            Long id,
            String name
    ) {}

    public record DomainOption(
            Long id,
            String name
    ) {}

    public record SpecialisationOption(
            Long id,
            String name
    ) {}
}