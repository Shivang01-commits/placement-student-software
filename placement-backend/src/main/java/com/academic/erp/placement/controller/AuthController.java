package com.academic.erp.placement.controller;

import com.academic.erp.placement.dto.AuthTokenResponse;
import com.academic.erp.placement.dto.RefreshTokenRequest;
import com.academic.erp.placement.service.AuthTokenService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthTokenService authTokenService;

    public AuthController(AuthTokenService authTokenService) {
        this.authTokenService = authTokenService;
    }

    // Exchange a valid refresh token for a new token pair.
    @PostMapping("/refresh")
    public ResponseEntity<AuthTokenResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {

        AuthTokenResponse response =
                authTokenService.refreshAccessToken(request.refreshToken());

        return ResponseEntity.ok(response);
    }

    // Revoke the refresh token when the user logs out.
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody RefreshTokenRequest request) {

        authTokenService.logout(request.refreshToken());

        return ResponseEntity.noContent().build();
    }
}
