package com.academic.erp.placement.controller;

import com.academic.erp.placement.dto.AdminLookupsResponse;
import com.academic.erp.placement.service.AdminLookupService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminLookupController {

    private final AdminLookupService adminLookupService;

    public AdminLookupController(AdminLookupService adminLookupService) {
        this.adminLookupService = adminLookupService;
    }

    // GET /api/admin/lookups
    @GetMapping("/lookups")
    public AdminLookupsResponse getLookups() {
        return adminLookupService.getLookups();
    }
}