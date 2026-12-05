package com.academic.erp.placement.controller;

import com.academic.erp.placement.dto.*;
import com.academic.erp.placement.service.PlacementAdminService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/placements")
public class PlacementAdminController {

    private final PlacementAdminService placementAdminService;

    public PlacementAdminController(
            PlacementAdminService placementAdminService) {
        this.placementAdminService = placementAdminService;
    }

    // Create a placement offer with its eligibility filters.
    @PostMapping
    public ResponseEntity<PlacementAdminResponse> createPlacement(
            @Valid @RequestBody CreatePlacementRequest request) {

        PlacementAdminResponse response =
                placementAdminService.createPlacement(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // View all placement offers with their eligibility filters.
    @GetMapping
    public ResponseEntity<List<PlacementListResponse>> getAllPlacements() {

        List<PlacementListResponse> placements =
                placementAdminService.getAllPlacements();

        return ResponseEntity.ok(placements);
    }

    // Update an existing placement offer and its eligibility filters.
    @PutMapping("/{placementId}")
    public ResponseEntity<PlacementAdminResponse> updatePlacement(
            @PathVariable Long placementId,
            @Valid @RequestBody CreatePlacementRequest request) {

        PlacementAdminResponse response =
                placementAdminService.updatePlacement(
                        placementId, request);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{placementId}/status")
    public ResponseEntity<PlacementAdminResponse> updatePlacementStatus(
            @PathVariable Long placementId,
            @Valid @RequestBody UpdatePlacementStatusRequest request
    ) {
        PlacementAdminResponse response =
                placementAdminService.updatePlacementStatus(
                        placementId,
                        request.status()
                );

        return ResponseEntity.ok(response);
    }

    // Retrieve all students who applied for a particular placement.
    @GetMapping("/{placementId}/applicants")
    public ResponseEntity<List<PlacementApplicantResponse>> getApplicants(
            @PathVariable Long placementId
    ) {
        List<PlacementApplicantResponse> applicants =
                placementAdminService.getApplicants(placementId);

        return ResponseEntity.ok(applicants);
    }

}
