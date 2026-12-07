
package com.academic.erp.placement.controller;

import com.academic.erp.placement.dto.AuthTokenResponse;
import com.academic.erp.placement.service.AuthTokenService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthTokenService authTokenService;

    public AuthController(AuthTokenService authTokenService) {
        this.authTokenService = authTokenService;
    }

    // Exchange the refresh token cookie for a new token pair.
    @PostMapping("/refresh")
    public ResponseEntity<Void> refresh(
            @CookieValue(value = "refreshToken", required = false)
            String refreshToken,
            HttpServletResponse response) {

        if (refreshToken == null || refreshToken.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Refresh token missing");
        }

        AuthTokenResponse tokens =
                authTokenService.refreshAccessToken(refreshToken);

        // Set the new access token cookie.
        Cookie accessCookie = new Cookie(
                "accessToken", tokens.accessToken());

        accessCookie.setHttpOnly(true);
        accessCookie.setSecure(false); // Local HTTP development only.
        accessCookie.setPath("/");
        accessCookie.setAttribute("SameSite", "Lax");
        accessCookie.setMaxAge(15 * 60);

        response.addCookie(accessCookie);

        // Set the rotated refresh token cookie.
        Cookie refreshCookie = new Cookie(
                "refreshToken", tokens.refreshToken());

        refreshCookie.setHttpOnly(true);
        refreshCookie.setSecure(false); // Local HTTP development only.
        refreshCookie.setPath("/");
        refreshCookie.setAttribute("SameSite", "Lax");
        refreshCookie.setMaxAge(7 * 24 * 60 * 60);

        response.addCookie(refreshCookie);

        return ResponseEntity.noContent().build();
    }

    // Revoke the refresh token and clear authentication cookies.
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(value = "refreshToken", required = false)
            String refreshToken,
            HttpServletResponse response) {

        // Clear authentication cookies first.
        Cookie accessCookie = new Cookie("accessToken", "");
        accessCookie.setHttpOnly(true);
        accessCookie.setSecure(false);
        accessCookie.setPath("/");
        accessCookie.setAttribute("SameSite", "Lax");
        accessCookie.setMaxAge(0);

        Cookie refreshCookie = new Cookie("refreshToken", "");
        refreshCookie.setHttpOnly(true);
        refreshCookie.setSecure(false);
        refreshCookie.setPath("/");
        refreshCookie.setAttribute("SameSite", "Lax");
        refreshCookie.setMaxAge(0);

        response.addCookie(accessCookie);
        response.addCookie(refreshCookie);

        // Then revoke the refresh token.
        if (refreshToken != null && !refreshToken.isBlank()) {
            authTokenService.logout(refreshToken);
        }

        return ResponseEntity.noContent().build();
    }
}
