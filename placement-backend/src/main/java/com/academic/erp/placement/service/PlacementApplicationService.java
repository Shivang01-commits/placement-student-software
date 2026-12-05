package com.academic.erp.placement.service;

import com.academic.erp.placement.dto.PlacementApplicationResponse;
import com.academic.erp.placement.entity.Placement;
import com.academic.erp.placement.entity.PlacementStudent;
import com.academic.erp.placement.entity.Student;

import com.academic.erp.placement.repository.PlacementRepository;
import com.academic.erp.placement.repository.PlacementStudentRepository;
import com.academic.erp.placement.repository.StudentCourseRepository;
import com.academic.erp.placement.repository.StudentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Service
public class PlacementApplicationService {

    private final StudentRepository studentRepository;
    private final PlacementRepository placementRepository;
    private final PlacementStudentRepository applicationRepository;
    private final StudentCourseRepository studentCourseRepository;
    private final StudentEligibilityService eligibilityService;
    private final FileStorageService fileStorageService;

    public PlacementApplicationService(
            StudentRepository studentRepository,
            PlacementRepository placementRepository,
            PlacementStudentRepository applicationRepository,
            StudentCourseRepository studentCourseRepository,
            StudentEligibilityService eligibilityService,
            FileStorageService fileStorageService) {

        this.studentRepository = studentRepository;
        this.placementRepository = placementRepository;
        this.applicationRepository = applicationRepository;
        this.studentCourseRepository = studentCourseRepository;
        this.eligibilityService = eligibilityService;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public PlacementApplicationResponse apply(
            Long studentId,
            Long placementId,
            MultipartFile cv,
            String about) {

        // Step 1: Verify that the student exists.
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student not found"));

        // Step 2: Verify that the placement exists.
        Placement placement = placementRepository.findById(placementId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Placement not found"));

        // Step 3: Prevent duplicate applications.
       if (applicationRepository
                .existsByPlacementIdAndStudentStudentId(
                        placementId, studentId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already applied for this placement");
        }


        // Step 4: Recheck eligibility on the backend.
        boolean eligible = eligibilityService
                .getEligibleOffers(studentId)
                .stream()
                .anyMatch(offer -> offer.id().equals(placementId));

        if (!eligible) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not eligible for this placement");
        }

        // Step 5: Calculate the grade to preserve an application snapshot.
        BigDecimal currentGrade =
                studentCourseRepository.calculateWeightedGrade(
                        studentId, LocalDate.now());

        if (currentGrade == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No completed course grades found");
        }

        // Step 6: Store the uploaded CV.
        String cvPath = fileStorageService.storeCv(cv);

        // Step 7: Create the application record.
        OffsetDateTime appliedAt = OffsetDateTime.now();

        PlacementStudent application = new PlacementStudent();

        application.setStudent(student);
        application.setPlacement(placement);
        application.setCvApplication(cvPath);
        application.setAbout(about);
        application.setAcceptance(null);
        application.setAppliedAt(appliedAt);
        application.setCgpaAtApplication(currentGrade);

        // Step 8: Save the application in PostgreSQL.
        PlacementStudent saved =
                applicationRepository.save(application);

        return new PlacementApplicationResponse(
                saved.getId(),
                placementId,
                studentId,
                "PENDING",
                currentGrade,
                appliedAt
        );
    }
}
