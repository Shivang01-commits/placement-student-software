package com.academic.erp.placement.controller;

import com.academic.erp.placement.dto.PlacementApplicationResponse;
import com.academic.erp.placement.service.PlacementApplicationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/applications")
public class PlacementApplicationController {

    private final PlacementApplicationService applicationService;

    public PlacementApplicationController(
            PlacementApplicationService applicationService) {
        this.applicationService = applicationService;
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

        PlacementApplicationResponse response =
                applicationService.apply(
                        studentId, placementId, cv, about);

        // HTTP 201 indicates that a new application was created.
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
