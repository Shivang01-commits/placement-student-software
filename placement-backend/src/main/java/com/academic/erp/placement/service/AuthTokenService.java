package com.academic.erp.placement.service;

import com.academic.erp.placement.dto.AuthTokenResponse;
import com.academic.erp.placement.entity.RefreshToken;
import com.academic.erp.placement.repository.RefreshTokenRepository;
import com.academic.erp.placement.security.JwtService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class AuthTokenService {

    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final long refreshExpirationMs;
    private final UserRoleService userRoleService;

    public AuthTokenService(
            JwtService jwtService,
            RefreshTokenRepository refreshTokenRepository,
            UserRoleService userRoleService,
            @Value("${app.jwt.refresh-expiration-ms}") long refreshExpirationMs) {

        this.jwtService = jwtService;
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRoleService = userRoleService;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    // Issue the initial access and refresh token pair after login.
    @Transactional
    public AuthTokenResponse createTokenPair(String email, String role) {

        UUID tokenFamily = UUID.randomUUID();

        String accessToken = jwtService.generateAccessToken(email, role);
        String refreshToken = jwtService.generateRefreshToken();

        saveRefreshToken(email, refreshToken, tokenFamily);

        return new AuthTokenResponse(
                accessToken,
                refreshToken,
                "Bearer",
                900
        );
    }

    // Validate a refresh token, revoke it and issue a replacement pair.
    // Changes must commit when a reused token triggers a 401 response.
    @Transactional(noRollbackFor = ResponseStatusException.class)
    public AuthTokenResponse refreshAccessToken(String rawRefreshToken) {

        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token is required"
            );
        }

        String tokenHash = jwtService.hashRefreshToken(rawRefreshToken);

        // Lock the token row to prevent concurrent refresh requests.
        RefreshToken storedToken = refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid refresh token"
                ));

        // If an already-used token is presented again, revoke its session.
        if (storedToken.getRevokedAt() != null) {
            refreshTokenRepository.revokeActiveTokensByFamily(
                    storedToken.getTokenFamily()
            );

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token reuse detected. Please log in again."
            );
        }

        OffsetDateTime now = OffsetDateTime.now();

        if (!storedToken.getExpiresAt().isAfter(now)) {
            storedToken.setRevokedAt(now);
            refreshTokenRepository.save(storedToken);

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token has expired. Please log in again."
            );
        }

        // Verify that the account still exists and determine its current role.
        String email = storedToken.getUserEmail();
        String role = userRoleService.getRoleByEmail(email);

        // Revoke the old token before creating its replacement.
        storedToken.setRevokedAt(now);
        refreshTokenRepository.save(storedToken);

        // Preserve the login session's token family during rotation.
        String newRefreshToken = jwtService.generateRefreshToken();

        saveRefreshToken(
                email,
                newRefreshToken,
                storedToken.getTokenFamily()
        );

        String accessToken = jwtService.generateAccessToken(email, role);

        return new AuthTokenResponse(
                accessToken,
                newRefreshToken,
                "Bearer",
                900
        );
    }

    // Store only the hash of the refresh token in PostgreSQL.
    private void saveRefreshToken(
            String email,
            String rawToken,
            UUID tokenFamily) {

        RefreshToken token = new RefreshToken();

        token.setUserEmail(email);
        token.setTokenHash(jwtService.hashRefreshToken(rawToken));
        token.setTokenFamily(tokenFamily);
        token.setExpiresAt(
                OffsetDateTime.now().plusNanos(
                        refreshExpirationMs * 1_000_000
                )
        );
        token.setCreatedAt(OffsetDateTime.now());

        refreshTokenRepository.save(token);
    }


    // Revoke the refresh token when the user logs out.
    @Transactional
    public void logout(String rawRefreshToken) {

        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }

        String tokenHash = jwtService.hashRefreshToken(rawRefreshToken);

        refreshTokenRepository.findByTokenHashForUpdate(tokenHash)
                .ifPresent(token -> {

                    // Revoke only if the token is currently active.
                    if (token.getRevokedAt() == null) {
                        token.setRevokedAt(OffsetDateTime.now());
                        refreshTokenRepository.save(token);
                    }
                });
    }

}
