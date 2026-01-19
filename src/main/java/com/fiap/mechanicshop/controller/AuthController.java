package com.fiap.mechanicshop.controller;

import com.fiap.mechanicshop.dto.request.auth.LoginRequestDTO;
import com.fiap.mechanicshop.dto.request.auth.RegisterRequestDTO;
import com.fiap.mechanicshop.dto.response.TokenResponseDTO;
import com.fiap.mechanicshop.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication REST controller.
 *
 * <p>Exposes endpoints for signing in, signing up, and refreshing tokens. This controller acts as a thin
 * adapter over {@link AuthService}.</p>
 *
 * <p><b>Base path:</b> {@code /api/v1/auth}</p>
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Authentication endpoints.")
@RequestMapping("/api/v1/auth")
public class AuthController {

    /**
     * Service responsible for authentication operations (sign-in, sign-up, and token refresh).
     */
    private final AuthService authService;

    /**
     * Authenticates a user and returns a token payload.
     *
     * @param request the login request containing document number and password
     * @return a {@link ResponseEntity} containing the generated {@link TokenResponseDTO}
     */
    @Operation(summary = "Sign in", description = "Authenticates a user and returns tokens.")
    @ApiResponse(responseCode = "200", description = "Authenticated")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "401", description = "Invalid credentials")
    @PostMapping("/signin")
    public ResponseEntity<TokenResponseDTO> signin(@RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.signin(request));
    }

    /**
     * Registers a new user and returns a token payload.
     *
     * @param request the registration request containing user data and roles
     * @return a {@link ResponseEntity} with HTTP 201 and the generated {@link TokenResponseDTO}
     */
    @Operation(summary = "Sign up", description = "Creates a new user and returns tokens.")
    @ApiResponse(responseCode = "201", description = "Created")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "409", description = "User already exists")
    @PostMapping("/signup")
    public ResponseEntity<TokenResponseDTO> signup(@RequestBody RegisterRequestDTO request) {
        return ResponseEntity.status(201).body(authService.signup(request));
    }

    /**
     * Refreshes tokens using refresh token rotation.
     *
     * <p>The refresh token is expected to be provided as a raw token string (no {@code Bearer } prefix),
     * following the service implementation that performs rotation via the persistence layer.</p>
     *
     * @param refreshToken the raw refresh token provided by the client
     * @return a {@link ResponseEntity} containing the refreshed {@link TokenResponseDTO}
     */
    @Operation(summary = "Refresh token", description = "Generates a new access token from a refresh token.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Refreshed")
    @ApiResponse(responseCode = "401", description = "Invalid/expired refresh token")
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponseDTO> refreshToken(
            @Parameter(description = "Raw refresh token", required = true)
            @RequestHeader("Authorization") String refreshToken
    ) {
        return ResponseEntity.ok(authService.refreshToken(refreshToken));
    }
}
