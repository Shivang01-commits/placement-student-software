package com.academic.erp.placement.service;

import com.academic.erp.placement.dto.*;

import com.academic.erp.placement.entity.*;

import com.academic.erp.placement.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class PlacementAdminService {

    private final PlacementRepository placementRepository;
    private final OrganisationRepository organisationRepository;
    private final DomainRepository domainRepository;
    private final SpecialisationRepository specialisationRepository;
    private final PlacementFilterRepository filterRepository;
    private final PlacementStudentRepository placementStudentRepository;

    public PlacementAdminService(
            PlacementRepository placementRepository,
            OrganisationRepository organisationRepository,
            DomainRepository domainRepository,
            SpecialisationRepository specialisationRepository,
            PlacementFilterRepository filterRepository,
            PlacementStudentRepository placementStudentRepository) {

        this.placementRepository = placementRepository;
        this.organisationRepository = organisationRepository;
        this.domainRepository = domainRepository;
        this.specialisationRepository = specialisationRepository;
        this.filterRepository = filterRepository;
        this.placementStudentRepository = placementStudentRepository;
    }

    // Create a placement offer and all its eligibility filters.
    @Transactional
    public PlacementAdminResponse createPlacement(
            CreatePlacementRequest request) {

        // Step 1: Verify that the organisation exists.
        Organisation organisation =
                organisationRepository.findById(request.organisationId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Organisation not found"));

        // Step 2: Validate the application deadline.
        if (request.applicationDeadline() != null
                && request.applicationDeadline()
                .isBefore(OffsetDateTime.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Application deadline must be in the future");
        }


        // Reject an offer if the same organisation has already
        // posted the same profile for the same application cycle.

// Check whether an equivalent offer already exists.
        boolean duplicate;

        if (request.applicationDeadline() == null) {

            // Both offers have no application deadline.
            duplicate = placementRepository.existsDuplicateOfferWithoutDeadline(
                    request.organisationId(),
                    request.profile()
            );

        } else {

            // Both offers have the same application deadline.
            duplicate = placementRepository.existsDuplicateOfferWithDeadline(
                    request.organisationId(),
                    request.profile(),
                    request.applicationDeadline()
            );
        }

        if (duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This organisation has already created an offer "
                            + "for this profile and application deadline"
            );
        }


        // Step 3: Create the placement entity.
        OffsetDateTime now = OffsetDateTime.now();

        Placement placement = new Placement();
        placement.setOrganisation(organisation);
        placement.setProfile(request.profile());
        placement.setDescription(request.description());
        placement.setIntake(request.intake());
        placement.setMinimumCgpa(request.minimumCgpa());
        placement.setApplicationDeadline(request.applicationDeadline());

        // New offers start as drafts until an admin opens them.
        placement.setStatus("DRAFT");
        placement.setCreatedAt(now);
        placement.setUpdatedAt(now);

        // Save first so that the placement gets its generated ID.
        Placement savedPlacement = placementRepository.save(placement);

        // Step 4: Create the eligibility filter rows.
        List<PlacementFilterRequest> requestedFilters =
                request.filters() == null
                        ? List.of()
                        : request.filters();

        for (PlacementFilterRequest filterRequest : requestedFilters) {

            // At least one criterion must be provided in each row.
            if (filterRequest.domainId() == null
                    && filterRequest.specialisationId() == null) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Each filter must specify a domain or specialisation");
            }

            Domain domain = null;
            Specialisation specialisation = null;

            // Find the domain if one was provided.
            if (filterRequest.domainId() != null) {
                domain = domainRepository.findById(
                                filterRequest.domainId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Domain not found"));
            }

            // Find the specialisation if one was provided.
            if (filterRequest.specialisationId() != null) {
                specialisation = specialisationRepository.findById(
                                filterRequest.specialisationId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Specialisation not found"));
            }

            // Associate the filter with the newly created placement.
            PlacementFilter filter = new PlacementFilter();
            filter.setPlacement(savedPlacement);
            filter.setDomain(domain);
            filter.setSpecialisation(specialisation);

            filterRepository.save(filter);
        }

        // Step 5: Return the created placement as a DTO.
        return toPlacementAdminResponse(savedPlacement);
    }


    // Retrieve all placement offers for admin management.
    @Transactional(readOnly = true)
    public List<PlacementListResponse> getAllPlacements() {

        // Fetch all offers, including DRAFT and CLOSED offers.
        List<Placement> placements = placementRepository.findAll();

        // Convert every placement entity into its response DTO.
        return placements.stream()
                .map(this::toPlacementListResponse)
                .toList();
    }

    // Convert a placement and its eligibility filters into a DTO.
    private PlacementListResponse toPlacementListResponse(
            Placement placement) {

        // Retrieve all eligibility filter rows for this placement.
        List<PlacementFilter> filters =
                filterRepository.findByPlacementId(placement.getId());

        // Convert each filter entity into a response DTO.
        List<PlacementFilterResponse> filterResponses =
                filters.stream()
                        .map(this::toFilterResponse)
                        .toList();

        return new PlacementListResponse(
                placement.getId(),
                placement.getOrganisation().getId(),
                placement.getOrganisation().getName(),
                placement.getProfile(),
                placement.getDescription(),
                placement.getIntake(),
                placement.getMinimumCgpa(),
                placement.getStatus(),
                placement.getApplicationDeadline(),
                placement.getCreatedAt(),
                filterResponses
        );
    }

    // Convert one eligibility filter into a response DTO.
    private PlacementFilterResponse toFilterResponse(
            PlacementFilter filter) {

        return new PlacementFilterResponse(
                filter.getId(),

                filter.getDomain() != null
                        ? filter.getDomain().getDomainId()
                        : null,

                filter.getDomain() != null
                        ? filter.getDomain().getProgram()
                        : null,

                filter.getSpecialisation() != null
                        ? filter.getSpecialisation().getSpecialisationId()
                        : null,

                filter.getSpecialisation() != null
                        ? filter.getSpecialisation().getName()
                        : null
        );
    }


    // Update an existing placement and replace its eligibility filters.
    @Transactional
    public PlacementAdminResponse updatePlacement(
            Long placementId,
            CreatePlacementRequest request) {

        // Step 1: Find the existing placement.
        Placement placement = placementRepository.findById(placementId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Placement not found"));

        // Step 2: Verify that the organisation exists.
        Organisation organisation =
                organisationRepository.findById(request.organisationId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Organisation not found"));

        // Step 3: Validate the application deadline.
        if (request.applicationDeadline() != null
                && request.applicationDeadline()
                .isBefore(OffsetDateTime.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Application deadline must be in the future");
        }

        // Step 4: Check for duplicate offers, excluding this placement.
        boolean duplicate;

        if (request.applicationDeadline() == null) {
            duplicate =
                    placementRepository
                            .existsDuplicateOfferWithoutDeadlineExcludingId(
                                    placementId,
                                    request.organisationId(),
                                    request.profile()
                            );
        } else {
            duplicate =
                    placementRepository
                            .existsDuplicateOfferWithDeadlineExcludingId(
                                    placementId,
                                    request.organisationId(),
                                    request.profile(),
                                    request.applicationDeadline()
                            );
        }

        if (duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another offer already exists for this organisation, "
                            + "profile and application deadline");
        }

        // Step 5: Update the placement's details.
        placement.setOrganisation(organisation);
        placement.setProfile(request.profile());
        placement.setDescription(request.description());
        placement.setIntake(request.intake());
        placement.setMinimumCgpa(request.minimumCgpa());
        placement.setApplicationDeadline(request.applicationDeadline());
        placement.setUpdatedAt(OffsetDateTime.now());

        Placement savedPlacement = placementRepository.save(placement);

        // Step 6: Remove the old eligibility filters.
        filterRepository.deleteByPlacementId(placementId);

        // Step 7: Insert the replacement filters.
        List<PlacementFilterRequest> requestedFilters =
                request.filters() == null
                        ? List.of()
                        : request.filters();

        for (PlacementFilterRequest filterRequest : requestedFilters) {

            if (filterRequest.domainId() == null
                    && filterRequest.specialisationId() == null) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Each filter must specify a domain or specialisation");
            }

            Domain domain = null;
            Specialisation specialisation = null;

            if (filterRequest.domainId() != null) {
                domain = domainRepository.findById(
                                filterRequest.domainId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Domain not found"));
            }

            if (filterRequest.specialisationId() != null) {
                specialisation = specialisationRepository.findById(
                                filterRequest.specialisationId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Specialisation not found"));
            }

            PlacementFilter filter = new PlacementFilter();
            filter.setPlacement(savedPlacement);
            filter.setDomain(domain);
            filter.setSpecialisation(specialisation);

            filterRepository.save(filter);
        }

        // Step 8: Return the updated placement.
        return toPlacementAdminResponse(savedPlacement);
    }

    @Transactional
    public PlacementAdminResponse updatePlacementStatus(
            Long placementId,
            String requestedStatus
    ) {
        // Find the placement or return 404 if it does not exist.
        Placement placement = placementRepository.findById(placementId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Placement not found with ID: " + placementId
                ));

        String newStatus = requestedStatus.trim().toUpperCase();

        // An offer cannot be opened after its application deadline.
        if ("OPEN".equals(newStatus)
                && placement.getApplicationDeadline() != null
                && !placement.getApplicationDeadline().isAfter(OffsetDateTime.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot open a placement after its application deadline"
            );
        }

        placement.setStatus(newStatus);
        placement.setUpdatedAt(OffsetDateTime.now());

        Placement updatedPlacement = placementRepository.save(placement);

        return toPlacementAdminResponse(updatedPlacement);
    }


    // Convert a placement entity into the response DTO used by admin APIs.
    private PlacementAdminResponse toPlacementAdminResponse(Placement placement) {

        return new PlacementAdminResponse(
                placement.getId(),
                placement.getOrganisation().getId(),
                placement.getOrganisation().getName(),
                placement.getProfile(),
                placement.getDescription(),
                placement.getIntake(),
                placement.getMinimumCgpa(),
                placement.getStatus(),
                placement.getApplicationDeadline(),
                placement.getCreatedAt()
        );
    }


    @Transactional(readOnly = true)
    public List<PlacementApplicantResponse> getApplicants(Long placementId) {

        // First verify that the placement offer exists.
        placementRepository.findById(placementId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Placement not found with ID: " + placementId
                ));

        // Fetch all applications for this placement.
        List<PlacementStudent> applications =
                placementStudentRepository.findApplicantsByPlacementId(placementId);

        // Convert each application into an applicant response.
        return applications.stream()
                .map(application -> {

                    var student = application.getStudent();

                    // Convert the nullable acceptance value into a readable status.
                    String status;

                    if (application.getAcceptance() == null) {
                        status = "PENDING";
                    } else if (application.getAcceptance()) {
                        status = "ACCEPTED";
                    } else {
                        status = "REJECTED";
                    }

                    return new PlacementApplicantResponse(
                            application.getId(),
                            student.getStudentId(),
                            student.getRollNumber(),
                            student.getFirstName(),
                            student.getLastName(),
                            student.getEmail(),

                            student.getDomain() != null
                                    ? student.getDomain().getProgram()
                                    : null,

                            student.getSpecialisation() != null
                                    ? student.getSpecialisation().getName()
                                    : null,

                            application.getCgpaAtApplication(),
                            application.getAppliedAt(),
                            status,
                            application.getAbout()
                    );
                })
                .toList();
    }



}
