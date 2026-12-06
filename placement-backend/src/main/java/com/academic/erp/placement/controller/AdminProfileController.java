package com.academic.erp.placement.controller;

import com.academic.erp.placement.dto.CurrentAdminResponse;
import com.academic.erp.placement.service.AdminProfileService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminProfileController {

    private final AdminProfileService adminProfileService;

    public AdminProfileController(AdminProfileService adminProfileService) {
        this.adminProfileService = adminProfileService;
    }

    // GET /api/admin/me
    @GetMapping("/me")
    public CurrentAdminResponse getCurrentAdmin() {
        return adminProfileService.getCurrentAdmin();
    }
}