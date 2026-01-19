package com.fiap.mechanicshop.security.config;

import com.fiap.mechanicshop.security.jwt.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Main Spring Security configuration for the application.
 *
 * <p>This configuration enables JWT-based stateless security. Authentication is performed by
 * {@link JwtAuthenticationFilter}, while authorization is enforced through path-based rules
 * mapping endpoints to required authorities and roles.</p>
 *
 * <p>Key features:
 * <ul>
 *   <li>Stateless session management (JWT, no server-side session).</li>
 *   <li>Public endpoints for authentication and API documentation.</li>
 *   <li>Authority-based access control for feature endpoints.</li>
 *   <li>Role-based access control for admin endpoints.</li>
 *   <li>JWT filter registered before {@link UsernamePasswordAuthenticationFilter}.</li>
 * </ul>
 * </p>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    /**
     * Filter responsible for extracting and validating JWTs from requests.
     */
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * Authentication provider used by Spring Security to authenticate credentials.
     */
    private final AuthenticationProvider authenticationProvider;

    /**
     * Builds and exposes the {@link SecurityFilterChain} for HTTP security.
     *
     * <p>Authorization rules:
     * <ul>
     *   <li><b>permitAll</b>: authentication endpoints and Swagger/OpenAPI resources.</li>
     *   <li><b>hasAuthority</b>: feature endpoints guarded by permission authorities.</li>
     *   <li><b>hasRole</b>: admin endpoints guarded by role.</li>
     *   <li><b>denyAll</b>: explicitly blocked paths.</li>
     * </ul>
     * </p>
     *
     * <p><b>Important:</b> The token refresh endpoint is configured as {@code permitAll} here because
     * it relies on validating the refresh token itself. If you want to require an authenticated user
     * in the security context for refresh, change it to {@code authenticated()} and ensure the refresh
     * token is parsed/validated before authorization is evaluated.</p>
     *
     * @param http the {@link HttpSecurity} builder
     * @return the configured {@link SecurityFilterChain}
     * @throws Exception if an error occurs while configuring HTTP security
     */
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorizeHttpRequests -> authorizeHttpRequests
                        .requestMatchers(
                                "/api/v1/auth/signin",
                                "/api/v1/auth/signup",
                                "/api/v1/auth/refresh",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/swagger-resources/**",
                                "/webjars/**"
                        ).permitAll()
                        .requestMatchers("/api/v1/menu/**").hasAuthority("PERM_MENU")
                        .requestMatchers("/api/v1/vehicle/**").hasAuthority("PERM_VEHICLE")
                        .requestMatchers("/api/v1/user/**").hasAuthority("PERM_USER")
                        .requestMatchers("/api/v1/vehicle-part/**").hasAuthority("PERM_VEHICLE_PART")
                        .requestMatchers("/api/v1/order/**").hasAuthority("PERM_ORDER")
                        .requestMatchers("/api/v1/service-order/**").hasAuthority("PERM_SERVICE_ORDER")
                        .requestMatchers("/api/v1/customer/**").hasAuthority("PERM_CUSTOMER")
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMINISTRATOR")
                        .requestMatchers("/users").denyAll()
                        .anyRequest().authenticated()
                )
                .cors(Customizer.withDefaults())
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
