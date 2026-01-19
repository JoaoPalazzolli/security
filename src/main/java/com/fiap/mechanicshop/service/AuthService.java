package com.fiap.mechanicshop.service;

import com.fiap.mechanicshop.domain.model.Profile;
import com.fiap.mechanicshop.domain.model.User;
import com.fiap.mechanicshop.dto.request.auth.LoginRequestDTO;
import com.fiap.mechanicshop.dto.request.auth.RegisterRequestDTO;
import com.fiap.mechanicshop.dto.response.TokenResponseDTO;
import com.fiap.mechanicshop.repository.ProfileRepository;
import com.fiap.mechanicshop.repository.UserRepository;
import com.fiap.mechanicshop.security.jwt.JwtService;
import com.fiap.mechanicshop.security.refresh.RefreshTokenService;
import io.jsonwebtoken.JwtException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Authentication application service.
 *
 * <p>Provides the main authentication flows:
 * <ul>
 *   <li><b>Sign in</b>: authenticates credentials via {@link AuthenticationManager} and issues tokens.</li>
 *   <li><b>Sign up</b>: creates a {@link User}, assigns {@link Profile}s based on the requested roles, and issues tokens.</li>
 *   <li><b>Refresh</b>: performs refresh token rotation (revokes the presented token) and issues a new token pair.</li>
 * </ul>
 * </p>
 *
 * <p>Access token generation is delegated to {@link JwtService}. Refresh tokens are handled via
 * {@link RefreshTokenService} (opaque token strategy with hashing and rotation). Persistence is handled by
 * {@link UserRepository} and {@link ProfileRepository}.</p>
 *
 * <p><b>Identifier:</b> This application uses {@code documentNumber} as the login identifier.</p>
 *
 * <p><b>Logging:</b> Emits informational logs for refresh operations.</p>
 *
 * <p><b>Note:</b> Even though the class name is {@code AuthService}, it is a concrete Spring {@link Service}
 * implementation (not an interface) and is intended to be used directly by controllers.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    /**
     * Service responsible for creating JWT access tokens (and associated metadata).
     */
    private final JwtService jwtService;

    /**
     * Repository used to persist users during registration.
     */
    private final UserRepository userRepository;

    /**
     * Repository used to resolve profiles to be assigned during registration.
     */
    private final ProfileRepository profileRepository;

    /**
     * Spring Security authentication manager used to validate credentials.
     */
    private final AuthenticationManager authenticationManager;

    /**
     * Password encoder used to hash passwords before persistence.
     */
    private final PasswordEncoder passwordEncoder;

    /**
     * Service responsible for issuing, validating, and rotating refresh tokens.
     */
    private final RefreshTokenService refreshTokenService;

    /**
     * Authenticates a user and returns a token payload.
     *
     * <p>On success, the authenticated principal returned by Spring Security is used to create the
     * token response returned to the client.</p>
     *
     * @param request the login request containing document number and password
     * @return a {@link TokenResponseDTO} containing the generated token pair and related timestamps
     * @throws BadCredentialsException if the provided credentials are invalid
     */
    public TokenResponseDTO signin(LoginRequestDTO request) {
        try {
            var auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.documentNumber(), request.password())
            );

            return jwtService.createToken((User) auth.getPrincipal());
        } catch (BadCredentialsException e) {
            // Keep the message generic to avoid leaking which part (username/password) is incorrect.
            throw new BadCredentialsException("Número do documento/senha inválidos!");
        }
    }

    /**
     * Registers a new user and returns a token payload.
     *
     * <p>This method:
     * <ul>
     *   <li>Resolves {@link Profile}s from the requested roles</li>
     *   <li>Creates a new {@link User} with an encoded password</li>
     *   <li>Marks the user as active</li>
     *   <li>Persists the user and issues a token response</li>
     * </ul>
     * </p>
     *
     * @param request the registration request containing user data and requested roles
     * @return a {@link TokenResponseDTO} containing the generated token pair and related timestamps
     */
    @Transactional
    public TokenResponseDTO signup(RegisterRequestDTO request) {
        Set<Profile> profiles = new HashSet<>(profileRepository.findByNameIn(request.userRole()));

        var user = User.builder()
                .name(request.name())
                .documentNumber(request.documentNumber())
                .passwordHash(passwordEncoder.encode(request.password()))
                .active(true)
                .build();

        user.getProfiles().addAll(profiles);

        userRepository.save(user);

        return jwtService.createToken(user);
    }

    /**
     * Refreshes tokens using refresh token rotation.
     *
     * <p>This method validates the provided refresh token (must exist, not be revoked, and not be expired),
     * revokes it (rotation), and then issues a new token response for the associated user.</p>
     *
     * @param refreshToken the raw refresh token provided by the client (no {@code Bearer } prefix expected)
     * @return a {@link TokenResponseDTO} containing the new token pair and related timestamps
     * @throws JwtException if the refresh token is invalid, revoked, or expired
     */
    @Transactional
    public TokenResponseDTO refreshToken(String refreshToken) {
        log.info("Refreshing token");
        var user = refreshTokenService.rotate(refreshToken);
        log.info("Token refreshed successfully. User ID: {}", user.getId());
        return jwtService.createToken(user);
    }
}
