package com.fiap.mechanicshop.security.user;

import com.fiap.mechanicshop.domain.model.User;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Utility class to retrieve the currently authenticated user from Spring Security's context.
 *
 * <p>This class reads the {@link org.springframework.security.core.Authentication#getPrincipal()}
 * from the {@link SecurityContextHolder} and casts it to {@link User}.</p>
 *
 * <p><b>Note:</b> This method assumes that the application stores a {@link User}
 * as the authentication principal. If the request is unauthenticated or a different principal type
 * is used, a {@link ClassCastException} or {@link NullPointerException} may occur.</p>
 */
public class CurrentUserProvider {

    /**
     * Returns the authenticated {@link User} from the current security context.
     *
     * @return the currently authenticated {@link User}
     */
    public static User getCurrentUserProvider() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
