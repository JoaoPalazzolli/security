package com.fiap.mechanicshop.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * JPA entity representing a refresh token used in JWT-based authentication.
 *
 * <p>Refresh tokens allow clients to obtain new access tokens without requiring the user to
 * re-enter credentials. Each token belongs to a {@link User}, has an expiration timestamp,
 * and can be revoked to support logout flows or incident response.</p>
 *
 * <p><b>Security considerations:</b>
 * <ul>
 *   <li>Persist tokens securely and avoid exposing them in logs.</li>
 *   <li>Always validate expiration and revocation status before issuing new tokens.</li>
 *   <li>Consider hashing the stored token value to mitigate database leakage risks.</li>
 * </ul>
 * </p>
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Entity
@Table(name = "refresh_token", uniqueConstraints = {
        @UniqueConstraint(name = "uk_refresh_token_token", columnNames = "token")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {

    /**
     * Unique identifier for the refresh token record.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    /**
     * The user that owns this refresh token.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_refresh_token_user")
    )
    private User user;

    /**
     * The refresh token value.
     *
     * <p>Must be unique across all tokens in the system.</p>
     */
    @Column(name = "token", nullable = false, unique = true, length = 500)
    private String token;

    /**
     * Timestamp when this token expires.
     *
     * <p>Expired tokens must not be accepted for token refresh operations.</p>
     */
    @Column(name = "expires_at", nullable = false)
    private OffsetDateTime expiresAt;

    /**
     * Indicates whether this token has been revoked.
     *
     * <p>Revoked tokens must not be accepted even if not expired.
     * This is useful for logout flows or security incidents.</p>
     */
    @Column(name = "revoked", nullable = false)
    @Builder.Default
    private Boolean revoked = false;

    /**
     * Timestamp when the token record was created.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    /**
     * Timestamp when the token record was last updated.
     */
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

}
