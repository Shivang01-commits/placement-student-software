package com.academic.erp.placement.service;

import com.academic.erp.placement.dto.StudentApplicationHistoryResponse;
import com.academic.erp.placement.entity.PlacementStudent;
import com.academic.erp.placement.repository.PlacementStudentRepository;
import com.academic.erp.placement.repository.StudentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class StudentApplicationHistoryService {

    private final StudentRepository studentRepository;
    private final PlacementStudentRepository applicationRepository;

    public StudentApplicationHistoryService(
            StudentRepository studentRepository,
            PlacementStudentRepository applicationRepository) {

        this.studentRepository = studentRepository;
        this.applicationRepository = applicationRepository;
    }

    // Retrieve all placement applications submitted by a student.
    public List<StudentApplicationHistoryResponse> getApplicationHistory(
            Long studentId) {

        // Step 1: Verify that the student exists.
        if (!studentRepository.existsById(studentId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Student not found");
        }

        // Step 2: Retrieve the student's applications.
        List<PlacementStudent> applications =
                applicationRepository.findApplicationHistory(studentId);

        // Step 3: Convert database entities into response DTOs.
        return applications.stream()
                .map(this::toResponse)
                .toList();
    }

    // Convert an application's Boolean acceptance value into readable status.
    private String getApplicationStatus(Boolean acceptance) {

        if (acceptance == null) {
            return "PENDING";
        }

        return acceptance ? "ACCEPTED" : "REJECTED";
    }

    // Convert an application entity into the frontend response format.
    private StudentApplicationHistoryResponse toResponse(
            PlacementStudent application) {

        return new StudentApplicationHistoryResponse(
                application.getId(),
                application.getPlacement().getId(),
                application.getPlacement()
                        .getOrganisation().getName(),
                application.getPlacement().getProfile(),
                application.getAppliedAt(),
                getApplicationStatus(application.getAcceptance()),
                application.getCgpaAtApplication()
        );
    }
}
