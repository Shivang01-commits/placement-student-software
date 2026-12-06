package com.academic.erp.placement.controller;

import com.academic.erp.placement.dto.CurrentStudentResponse;
import com.academic.erp.placement.dto.EligibleOfferResponse;
import com.academic.erp.placement.service.StudentAccessService;
import com.academic.erp.placement.service.StudentEligibilityService;

import com.academic.erp.placement.service.StudentProfileService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentPlacementController {

    private final StudentEligibilityService eligibilityService;
    private final StudentAccessService studentAccessService;
    private final StudentProfileService studentProfileService;


    public StudentPlacementController(
            StudentEligibilityService eligibilityService,
    StudentAccessService studentAccessService,
            StudentProfileService studentProfileService
            ) {
        this.eligibilityService = eligibilityService;
        this.studentAccessService = studentAccessService;
        this.studentProfileService = studentProfileService;
    }

    // GET /api/students/{studentId}/eligible-offers
    @GetMapping("/{studentId}/eligible-offers")
    public List<EligibleOfferResponse> getEligibleOffers(
            @PathVariable Long studentId) {

        // Ensure the requested student is the currently logged-in student.
        studentAccessService.verifyStudentAccess(studentId);

        return eligibilityService.getEligibleOffers(studentId);
    }

    @GetMapping("/me")
    public CurrentStudentResponse getCurrentStudent() {
        return studentProfileService.getCurrentStudent();
    }

}
