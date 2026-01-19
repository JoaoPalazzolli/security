package com.fiap.mechanicshop.security.refresh;

import com.fiap.mechanicshop.domain.model.RefreshToken;
import com.fiap.mechanicshop.domain.model.User;
import com.fiap.mechanicshop.repository.RefreshTokenRepository;
import io.jsonwebtoken.JwtException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

/**
 * Service responsible for issuing and rotating refresh tokens.
 *
 * <p>This service implements an <b>opaque refresh token</b> strategy:
 * <ul>
 *   <li>A random refresh token is generated and returned to the client.</li>
 *   <li>Only a hash of the token is stored in the database (recommended for security).</li>
 *   <li>On refresh, the provided token is validated (exists, not revoked, not expired).</li>
 *   <li>Rotation revokes the current refresh token, returning the associated {@link User} so
 *       a new refresh token can be issued.</li>
 * </ul>
 * </p>
 */
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    /**
     * Repository used to persist and query refresh tokens.
     */
    private final RefreshTokenRepository refreshTokenRepository;

    /**
     * Creates and persists a new refresh token for the given user.
     *
     * <p>The raw token is generated via {@link RefreshTokenGenerator} and hashed using
     * {@link TokenHasher#sha256(String)} before being persisted. The raw token is returned
     * to the caller and should be treated as a secret.</p>
     *
     * @param user the user who will own the refresh token
     * @param expiresAt the timestamp when the refresh token should expire
     * @return the raw refresh token value (only returned once; not stored in plain text)
     */
    @Transactional
    public String create(User user, OffsetDateTime expiresAt) {
        String raw = RefreshTokenGenerator.generate();
        String hash = TokenHasher.sha256(raw);

        RefreshToken entity = RefreshToken.builder()
                .user(user)
                .token(hash)
                .expiresAt(expiresAt)
                .revoked(false)
                .createdAt(OffsetDateTime.now())
                .updatedAt(null)
                .build();

        refreshTokenRepository.save(entity);
        return raw;
    }

    /**
     * Validates and rotates a refresh token.
     *
     * <p>If the provided token is valid (exists, not revoked, not expired), this method revokes it
     * and returns the associated {@link User}. The caller is expected to issue a new refresh token
     * (and access token) afterwards.</p>
     *
     * @param rawRefreshToken the raw refresh token provided by the client
     * @return the {@link User} associated with the validated refresh token
     * @throws JwtException if the refresh token is invalid, revoked, or expired
     */
    @Transactional
    public User rotate(String rawRefreshToken) {
        String hash = TokenHasher.sha256(rawRefreshToken);

        RefreshToken rt = refreshTokenRepository
                .findValidByHash(hash, OffsetDateTime.now())
                .orElseThrow(() -> new JwtException("Token de atualização inválido"));

        rt.setRevoked(true);
        rt.setUpdatedAt(OffsetDateTime.now());

        refreshTokenRepository.save(rt);

        return rt.getUser();
    }
}
