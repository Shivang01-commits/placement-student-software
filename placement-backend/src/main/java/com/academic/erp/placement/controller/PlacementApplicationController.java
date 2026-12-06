package com.academic.erp.placement.controller;

import com.academic.erp.placement.dto.CurrentStudentResponse;
import com.academic.erp.placement.dto.PlacementApplicationResponse;
import com.academic.erp.placement.dto.StudentApplicationHistoryResponse;
import com.academic.erp.placement.service.PlacementApplicationService;

import com.academic.erp.placement.service.StudentAccessService;
import com.academic.erp.placement.service.StudentApplicationHistoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.academic.erp.placement.service.StudentProfileService;
import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class PlacementApplicationController {

    private final PlacementApplicationService applicationService;
    private final StudentApplicationHistoryService historyService;
    private final StudentAccessService studentAccessService;

    public PlacementApplicationController(
            PlacementApplicationService applicationService,
            StudentApplicationHistoryService historyService,
            StudentAccessService studentAccessService
            ) {
        this.applicationService = applicationService;
        this.historyService = historyService;
        this.studentAccessService = studentAccessService;

    }

    // Submit a placement application along with the student's CV.
    @PostMapping(
            value = "/{studentId}/{placementId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<PlacementApplicationResponse> apply(
            @PathVariable Long studentId,
            @PathVariable Long placementId,
            @RequestParam("cv") MultipartFile cv,
            @RequestParam(required = false) String about) {

        // Ensure the requested student is the currently logged-in student.
        studentAccessService.verifyStudentAccess(studentId);

        PlacementApplicationResponse response =
                applicationService.apply(
                        studentId, placementId, cv, about);

        // HTTP 201 indicates that a new application was created.
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Retrieve the complete application history of a student.
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentApplicationHistoryResponse>>
    getApplicationHistory(@PathVariable Long studentId) {

        // Ensure the requested student is the currently logged-in student.
        studentAccessService.verifyStudentAccess(studentId);

        List<StudentApplicationHistoryResponse> history =
                historyService.getApplicationHistory(studentId);

        return ResponseEntity.ok(history);
    }
}
