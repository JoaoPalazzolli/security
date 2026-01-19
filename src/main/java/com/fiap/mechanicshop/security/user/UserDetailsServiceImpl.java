package com.fiap.mechanicshop.security.user;

import com.fiap.mechanicshop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

/**
 * {@link UserDetailsService} implementation backed by {@link UserRepository}.
 *
 * <p>Loads authentication data for Spring Security by searching users by document number (e.g., CPF).
 * This aligns with {@link com.fiap.mechanicshop.domain.model.User#getUsername()}, which returns the
 * user's {@code documentNumber}.</p>
 */
@Component
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    /**
     * Repository used to fetch users from persistence storage.
     */
    private final UserRepository userRepository;

    /**
     * Loads a user by username.
     *
     * <p>In this application, the "username" is treated as the user's document number (e.g., CPF).</p>
     *
     * @param username the username (document number) used to locate the user
     * @return the {@link UserDetails} instance for authentication/authorization
     * @throws UsernameNotFoundException if no user exists with the given document number
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findUserByDocumentNumber(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found!"));
    }

}
