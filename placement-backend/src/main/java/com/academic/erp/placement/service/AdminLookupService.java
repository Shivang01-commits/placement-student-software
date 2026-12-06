package com.academic.erp.placement.service;

import com.academic.erp.placement.dto.AdminLookupsResponse;
import com.academic.erp.placement.repository.OrganisationRepository;
import com.academic.erp.placement.repository.DomainRepository;
import com.academic.erp.placement.repository.SpecialisationRepository;

import org.springframework.stereotype.Service;

@Service
public class AdminLookupService {

    private final OrganisationRepository organisationRepository;
    private final DomainRepository domainRepository;
    private final SpecialisationRepository specialisationRepository;

    public AdminLookupService(
            OrganisationRepository organisationRepository,
            DomainRepository domainRepository,
            SpecialisationRepository specialisationRepository
    ) {
        this.organisationRepository = organisationRepository;
        this.domainRepository = domainRepository;
        this.specialisationRepository = specialisationRepository;
    }

    public AdminLookupsResponse getLookups() {

        // Fetch all organisations for the offer form dropdown.
        var organisations = organisationRepository.findAll()
                .stream()
                .map(org -> new AdminLookupsResponse.OrganisationOption(
                        org.getId(),
                        org.getName()
                ))
                .toList();

        // Domain's display name is stored in its program field.
        var domains = domainRepository.findAll()
                .stream()
                .map(domain -> new AdminLookupsResponse.DomainOption(
                        domain.getDomainId(),
                        domain.getProgram()
                ))
                .toList();

        var specialisations = specialisationRepository.findAll()
                .stream()
                .map(spec -> new AdminLookupsResponse.SpecialisationOption(
                        spec.getSpecialisationId(),
                        spec.getName()
                ))
                .toList();

        return new AdminLookupsResponse(
                organisations,
                domains,
                specialisations
        );
    }
}