package com.fiap.mechanicshop.repository;

import com.fiap.mechanicshop.domain.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link RefreshToken} persistence operations.
 *
 * <p>Provides standard CRUD operations via {@link JpaRepository} and custom queries to
 * retrieve refresh tokens used in token refresh flows.</p>
 */
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    /**
     * Finds a valid (non-revoked, non-expired) refresh token by its stored hash.
     *
     * <p>This query:
     * <ul>
     *   <li>Searches by the token hash (recommended approach to avoid storing raw tokens)</li>
     *   <li>Ensures the token is not revoked</li>
     *   <li>Ensures the token has not expired relative to {@code now}</li>
     *   <li>Eagerly fetches the associated {@code user} to avoid lazy-loading issues</li>
     * </ul>
     * </p>
     *
     * @param hash the stored refresh token hash to match
     * @param now the current timestamp used to validate expiration
     * @return an {@link Optional} containing the valid {@link RefreshToken} if found, or empty otherwise
     */
    @Query("""
                SELECT rt FROM RefreshToken rt
                LEFT JOIN FETCH rt.user u
                WHERE rt.token = :hash
                  AND rt.revoked = false
                  AND rt.expiresAt > :now
            """)
    Optional<RefreshToken> findValidByHash(String hash, OffsetDateTime now);
}
