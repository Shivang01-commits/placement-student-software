package com.academic.erp.placement.service;

import com.academic.erp.placement.dto.EligibleOfferResponse;
import com.academic.erp.placement.entity.*;
import com.academic.erp.placement.repository.*;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class StudentEligibilityService {

    private final StudentRepository studentRepository;
    private final PlacementRepository placementRepository;
    private final PlacementFilterRepository filterRepository;
    private final StudentCourseRepository studentCourseRepository;

    public StudentEligibilityService(
            StudentRepository studentRepository,
            PlacementRepository placementRepository,
            PlacementFilterRepository filterRepository,
            StudentCourseRepository studentCourseRepository) {

        this.studentRepository = studentRepository;
        this.placementRepository = placementRepository;
        this.filterRepository = filterRepository;
        this.studentCourseRepository = studentCourseRepository;
    }

    // Find all placement offers for which a student is eligible.
    public List<EligibleOfferResponse> getEligibleOffers(Long studentId) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Student not found"));

        // Calculate the student's credit-weighted grade.
        BigDecimal studentGrade =
                studentCourseRepository.calculateWeightedGrade(
                        studentId, LocalDate.now());

        if (studentGrade == null) {
            return List.of();
        }

        List<Placement> openOffers =
                placementRepository.findByStatus("OPEN");

        // Apply eligibility rules and convert eligible offers into DTOs.
        return openOffers.stream()
                .filter(this::isNotExpired)
                .filter(offer ->
                        studentGrade.compareTo(offer.getMinimumCgpa()) >= 0)
                .filter(offer ->
                        matchesDomainAndSpecialisation(offer, student))
                .map(this::toResponse)
                .toList();
    }

    private boolean isNotExpired(Placement offer) {
        return offer.getApplicationDeadline() == null
                || !offer.getApplicationDeadline()
                .isBefore(OffsetDateTime.now());
    }

    private boolean matchesDomainAndSpecialisation(
            Placement offer, Student student) {

        List<PlacementFilter> filters =
                filterRepository.findByPlacementId(offer.getId());

        if (filters.isEmpty()) {
            return true;
        }

        return filters.stream().anyMatch(filter -> {

            boolean domainMatches =
                    filter.getDomain() == null
                            || filter.getDomain().getDomainId()
                            .equals(student.getDomain().getDomainId());

            boolean specialisationMatches =
                    filter.getSpecialisation() == null
                            || (student.getSpecialisation() != null
                            && filter.getSpecialisation()
                            .getSpecialisationId()
                            .equals(student.getSpecialisation()
                                    .getSpecialisationId()));

            return domainMatches && specialisationMatches;
        });
    }

    // Convert the database entity into the response DTO.
    private EligibleOfferResponse toResponse(Placement offer) {

        return new EligibleOfferResponse(
                offer.getId(),
                offer.getOrganisation().getName(),
                offer.getProfile(),
                offer.getDescription(),
                offer.getIntake(),
                offer.getMinimumCgpa(),
                offer.getApplicationDeadline()
        );
    }
}
