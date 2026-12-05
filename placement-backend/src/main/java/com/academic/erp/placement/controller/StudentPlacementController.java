package com.academic.erp.placement.controller;

import com.academic.erp.placement.dto.EligibleOfferResponse;
import com.academic.erp.placement.service.StudentEligibilityService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentPlacementController {

    private final StudentEligibilityService eligibilityService;

    public StudentPlacementController(
            StudentEligibilityService eligibilityService) {
        this.eligibilityService = eligibilityService;
    }

    // GET /api/students/{studentId}/eligible-offers
    @GetMapping("/{studentId}/eligible-offers")
    public List<EligibleOfferResponse> getEligibleOffers(
            @PathVariable Long studentId) {

        return eligibilityService.getEligibleOffers(studentId);
    }
}
