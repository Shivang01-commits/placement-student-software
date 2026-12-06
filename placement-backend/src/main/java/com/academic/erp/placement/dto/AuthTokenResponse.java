package com.academic.erp.placement.dto;

// Tokens returned after login or successful token refresh.
public record AuthTokenResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn
) {
}
