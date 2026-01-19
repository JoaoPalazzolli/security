package com.fiap.mechanicshop.security.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Spring Security authentication configuration.
 *
 * <p>Defines beans required for authentication, including:
 * <ul>
 *   <li>{@link AuthenticationManager} obtained from {@link AuthenticationConfiguration}</li>
 *   <li>{@link AuthenticationProvider} backed by a {@link UserDetailsService}</li>
 *   <li>{@link PasswordEncoder} using BCrypt</li>
 * </ul>
 * </p>
 */
@Configuration
@RequiredArgsConstructor
public class AuthenticationConfig {

    /**
     * Loads user details from the configured source (e.g., database).
     */
    private final UserDetailsService userDetailsService;

    /**
     * Exposes the {@link AuthenticationManager} provided by Spring Security.
     *
     * @param configuration the authentication configuration managed by Spring
     * @return the application's {@link AuthenticationManager}
     * @throws Exception if the authentication manager cannot be created
     */
    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /**
     * Creates an {@link AuthenticationProvider} that authenticates against the configured
     * {@link UserDetailsService} using a BCrypt password encoder.
     *
     * @return the configured {@link AuthenticationProvider}
     */
    @Bean
    AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(userDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }

    /**
     * Password encoder used to hash and verify user passwords.
     *
     * @return a {@link BCryptPasswordEncoder} instance
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
