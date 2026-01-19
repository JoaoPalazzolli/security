package com.fiap.mechanicshop.security.jwt;

import com.fiap.mechanicshop.domain.model.User;
import com.fiap.mechanicshop.dto.response.TokenResponseDTO;
import com.fiap.mechanicshop.security.jwt.properties.TokenProperties;
import com.fiap.mechanicshop.security.refresh.RefreshTokenService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Service responsible for creating and validating JWT tokens.
 *
 * <p>This service encapsulates JWT operations such as:
 * <ul>
 *   <li>Extracting token claims (e.g., subject/username and expiration)</li>
 *   <li>Validating JWTs against a {@link UserDetails} principal</li>
 *   <li>Issuing an access token (JWT) and a refresh token (persisted via {@link RefreshTokenService})</li>
 * </ul>
 * </p>
 *
 * <p>Configuration is provided via {@link TokenProperties}:
 * <ul>
 *   <li>{@code security.jwt.access-ttl-ms}: access token TTL</li>
 *   <li>{@code security.jwt.refresh-ttl-ms}: refresh token TTL</li>
 *   <li>{@code security.jwt.security-key}: Base64-encoded signing key</li>
 * </ul>
 * </p>
 *
 * <p><b>Note:</b> This implementation issues refresh tokens through {@link RefreshTokenService}
 * (recommended), instead of generating refresh tokens as JWTs.</p>
 */
@Service
@RequiredArgsConstructor
public class JwtService {

    /**
     * JWT settings such as TTLs and signing key.
     */
    private final TokenProperties tokenProperties;

    /**
     * Service responsible for creating and validating persisted refresh tokens.
     */
    private final RefreshTokenService refreshTokenService;

    /**
     * Extracts the username (subject) from the given JWT.
     *
     * @param token the JWT string
     * @return the username/subject stored in the token
     */
    public String extractUsername(String token) {
        return extractClaims(token, Claims::getSubject);
    }

    /**
     * Validates a JWT against the provided user details.
     *
     * <p>A token is considered valid when:
     * <ul>
     *   <li>It is not null/blank</li>
     *   <li>The subject matches {@link UserDetails#getUsername()}</li>
     *   <li>The token is not expired</li>
     * </ul>
     * </p>
     *
     * @param token the JWT string
     * @param user the expected user details
     * @return {@code true} if the token is valid for the given user; {@code false} otherwise
     * @throws JwtException if the token is missing or blank
     */
    public boolean isTokenValid(String token, UserDetails user) {
        if (token == null || token.isBlank()) {
            throw new JwtException("Missing Authorization header");
        }

        return user.getUsername().equals(extractUsername(token)) && !isTokenExpired(token);
    }

    /**
     * Creates a {@link TokenResponseDTO} for the given authenticated user without additional claims.
     *
     * @param user the authenticated user entity
     * @return a {@link TokenResponseDTO} containing access token, refresh token, and timestamps
     */
    public TokenResponseDTO createToken(User user) {
        return createToken(new HashMap<>(), user);
    }

    /**
     * Creates a {@link TokenResponseDTO} for the given user and extra claims.
     *
     * <p>This method generates:
     * <ul>
     *   <li>an access token (JWT) with {@code accessTtlMs}</li>
     *   <li>a refresh token persisted through {@link RefreshTokenService} with {@code refreshTtlMs}</li>
     * </ul>
     * </p>
     *
     * @param extraClaims additional claims to embed in the access token
     * @param user the authenticated user entity
     * @return a {@link TokenResponseDTO} containing access token, refresh token, and timestamps
     */
    public TokenResponseDTO createToken(Map<String, Object> extraClaims, User user) {
        OffsetDateTime issuedAt = OffsetDateTime.now();
        OffsetDateTime accessTokenTime = issuedAt.plus(Duration.ofSeconds(tokenProperties.getAccessTtlMs()));
        OffsetDateTime refreshTokenTime = issuedAt.plus(Duration.ofSeconds(tokenProperties.getRefreshTtlMs()));

        return new TokenResponseDTO(
                generateToken(extraClaims, user, Date.from(accessTokenTime.toInstant())),
                refreshTokenService.create(user, refreshTokenTime),
                accessTokenTime,
                refreshTokenTime,
                issuedAt
        );
    }

    /**
     * Generates a signed JWT with the provided claims and expiration date.
     *
     * @param extraClaims additional claims to set in the token
     * @param userDetails the user whose username will be used as the token subject
     * @param expirationTime the absolute expiration date/time
     * @return the generated JWT string
     */
    private String generateToken(Map<String, Object> extraClaims, UserDetails userDetails, Date expirationTime) {
        return Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(expirationTime)
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Checks whether the given JWT is expired.
     *
     * @param token the JWT string
     * @return {@code true} if the token is expired; {@code false} otherwise
     */
    private boolean isTokenExpired(String token) {
        return extractClaims(token, Claims::getExpiration).before(new Date());
    }

    /**
     * Extracts a specific claim from a token using a resolver function.
     *
     * @param token the JWT string
     * @param claimsResolver function used to map {@link Claims} to a desired value
     * @param <T> the type of the extracted claim value
     * @return the extracted claim value
     */
    private <T> T extractClaims(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Parses the JWT and returns all claims contained in the token body.
     *
     * @param token the JWT string
     * @return the parsed {@link Claims}
     */
    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Builds the signing key used for JWT signing and verification.
     *
     * @return the HMAC signing {@link Key}
     */
    private Key getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(tokenProperties.getSecurityKey());
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
