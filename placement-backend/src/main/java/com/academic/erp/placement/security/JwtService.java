package com.academic.erp.placement.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Date;
import java.util.HexFormat;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long accessExpirationMs;

    private final SecureRandom secureRandom = new SecureRandom();

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-expiration-ms}") long accessExpirationMs) {

        // Decode the Base64 secret used to sign access tokens.
        this.signingKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret)
        );

        this.accessExpirationMs = accessExpirationMs;
    }

    // Generate a short-lived JWT for accessing protected APIs.
    public String generateAccessToken(String email, String role) {

        Date now = new Date();
        Date expiry = new Date(now.getTime() + accessExpirationMs);

        return Jwts.builder()
                .subject(email)
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    // Generate a cryptographically random refresh token.
    public String generateRefreshToken() {

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    // Store only the SHA-256 hash of the refresh token in the database.
    public String hashRefreshToken(String refreshToken) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    refreshToken.getBytes(java.nio.charset.StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Could not hash refresh token", exception
            );
        }
    }

    // Extract the email from an access token.
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    // Extract the role from an access token.
    public String extractRole(String token) {
        return extractAllClaims(token).get("role", String.class);
    }

    // Validate the access token's signature, expiry and expected email.
    public boolean isAccessTokenValid(String token, String expectedEmail) {

        try {
            Claims claims = extractAllClaims(token);

            return claims.getSubject().equals(expectedEmail)
                    && claims.getExpiration().after(new Date());

        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }

    // Parse the JWT and verify its signature.
    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
