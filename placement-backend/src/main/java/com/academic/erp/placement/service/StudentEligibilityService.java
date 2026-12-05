package com.academic.erp.placement.service;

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

    // Return all placement offers for which the student is eligible.
    public List<Placement> getEligibleOffers(Long studentId) {

        // Step 1: Find the student.
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Student not found"));

        // Step 2: Calculate the student's weighted grade.
        BigDecimal studentGrade =
                studentCourseRepository.calculateWeightedGrade(
                        studentId, LocalDate.now());

        // A student with no completed courses cannot meet the grade requirement.
        if (studentGrade == null) {
            return List.of();
        }

        // Step 3: Get all currently open offers.
        List<Placement> openOffers =
                placementRepository.findByStatus("OPEN");

        // Step 4: Keep only offers that satisfy every eligibility condition.
        return openOffers.stream()
                .filter(offer -> isNotExpired(offer))
                .filter(offer ->
                        studentGrade.compareTo(offer.getMinimumCgpa()) >= 0)
                .filter(offer ->
                        matchesDomainAndSpecialisation(offer, student))
                .toList();
    }

    // Check whether the application deadline has passed.
    // A null deadline means there is no deadline restriction.
    private boolean isNotExpired(Placement offer) {
        return offer.getApplicationDeadline() == null
                || !offer.getApplicationDeadline()
                .isBefore(OffsetDateTime.now());
    }

    // Check the offer's domain and specialisation filters.
    private boolean matchesDomainAndSpecialisation(
            Placement offer, Student student) {

        List<PlacementFilter> filters =
                filterRepository.findByPlacementId(offer.getId());

        // No filter rows means there are no restrictions.
        if (filters.isEmpty()) {
            return true;
        }

        // Each filter row is an allowed combination.
        // A match in any row makes the student eligible for this condition.
        return filters.stream().anyMatch(filter -> {

            boolean domainMatches =
                    filter.getDomain() == null
                            || filter.getDomain().getDomainId()
                            .equals(student.getDomain().getDomainId());

            boolean specialisationMatches =
                    filter.getSpecialisation() == null
                            || (student.getSpecialisation() != null
                            && filter.getSpecialisation().getSpecialisationId()
                            .equals(student.getSpecialisation()
                                    .getSpecialisationId()));

            // Domain AND specialisation within one row.
            return domainMatches && specialisationMatches;
        });
    }
}
