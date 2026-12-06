package com.academic.erp.placement.repository;

import com.academic.erp.placement.entity.RefreshToken;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {

    // Find a refresh token and lock its database row during rotation.
    // This prevents two simultaneous requests from using the same token.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT rt
            FROM RefreshToken rt
            WHERE rt.tokenHash = :tokenHash
            """)
    Optional<RefreshToken> findByTokenHashForUpdate(
            @Param("tokenHash") String tokenHash
    );

    // Revoke every refresh token belonging to a login session.
    @Modifying
    @Query("""
            UPDATE RefreshToken rt
            SET rt.revokedAt = CURRENT_TIMESTAMP
            WHERE rt.tokenFamily = :tokenFamily
              AND rt.revokedAt IS NULL
            """)
    int revokeActiveTokensByFamily(
            @Param("tokenFamily") UUID tokenFamily
    );
}
