package com.fiap.mechanicshop.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT authentication filter executed once per request.
 *
 * <p>This filter:
 * <ul>
 *   <li>Reads the {@code Authorization} header and expects a {@code Bearer <token>} format.</li>
 *   <li>Extracts the username from the token using {@link JwtService}.</li>
 *   <li>Loads the user details via {@link UserDetailsService}.</li>
 *   <li>Validates the token and, if valid, populates the {@link SecurityContextHolder} with an authenticated principal.</li>
 * </ul>
 * </p>
 *
 * <p>If the header is missing/invalid, the request proceeds without authentication.</p>
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /**
     * Service responsible for extracting claims and validating JWT tokens.
     */
    private final JwtService jwtService;

    /**
     * Service used to load user details by username (e.g., email).
     */
    private final UserDetailsService userDetailsService;

    /**
     * Performs JWT extraction, validation, and authentication context population.
     *
     * @param request the current HTTP request
     * @param response the current HTTP response
     * @param filterChain the remaining filter chain
     * @throws ServletException if the filter encounters a servlet error
     * @throws IOException if the filter encounters an I/O error
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        final String authToken = request.getHeader("Authorization");

        // No Bearer token: continue without authentication.
        if (authToken == null || !authToken.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String token = authToken.substring("Bearer ".length());
        final String username = jwtService.extractUsername(token);

        // Only authenticate if we have a username and there is no existing authentication.
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            var user = userDetailsService.loadUserByUsername(username);

            if (jwtService.isTokenValid(token, user)) {

                UsernamePasswordAuthenticationToken authenticationToken =
                        new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());

                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
        }

        filterChain.doFilter(request, response);
    }
}
