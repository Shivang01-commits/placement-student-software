package com.academic.erp.placement.controller;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CsrfController {

    // GET /api/csrf
    // Makes the CSRF token available to the frontend.
    @GetMapping("/api/csrf")
    public CsrfToken getCsrfToken(HttpServletRequest request) {

        return (CsrfToken) request.getAttribute(
                CsrfToken.class.getName()
        );
    }
}
