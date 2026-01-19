package com.fiap.mechanicshop.security.jwt.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT configuration properties.
 *
 * <p>Values are bound from application configuration using the {@code security.jwt} prefix.</p>
 *
 * <p>Typical properties:
 * <ul>
 *   <li>{@code security.jwt.access-ttl-ms}: access token time-to-live in milliseconds</li>
 *   <li>{@code security.jwt.refresh-ttl-ms}: refresh token time-to-live in milliseconds</li>
 *   <li>{@code security.jwt.security-key}: Base64-encoded signing key used to sign/verify JWTs</li>
 * </ul>
 * </p>
 */
@Component
@ConfigurationProperties(prefix = "security.jwt")
@Data
public class TokenProperties {

    /**
     * Access token time-to-live (TTL) in milliseconds.
     */
    private long accessTtlMs;

    /**
     * Refresh token time-to-live (TTL) in milliseconds.
     */
    private long refreshTtlMs;

    /**
     * Base64-encoded secret key used to sign and verify JWTs.
     */
    private String securityKey;
}
