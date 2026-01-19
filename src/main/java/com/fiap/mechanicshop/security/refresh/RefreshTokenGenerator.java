package com.fiap.mechanicshop.security.refresh;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utility class responsible for generating cryptographically secure refresh token values.
 *
 * <p>This generator creates a random 64-byte token and encodes it using URL-safe Base64
 * without padding, making it suitable for usage in HTTP headers and URLs.</p>
 *
 * <p><b>Security note:</b> Generated tokens should be treated as secrets:
 * avoid logging them and consider storing only a hash in the database.</p>
 */
public final class RefreshTokenGenerator {

    /**
     * Shared secure random generator used to produce token bytes.
     */
    private static final SecureRandom RNG = new SecureRandom();

    /**
     * Generates a new refresh token value.
     *
     * @return a URL-safe Base64 string (no padding) representing a 64-byte random token
     */
    public static String generate() {
        byte[] bytes = new byte[64];
        RNG.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Prevents instantiation of this utility class.
     */
    private RefreshTokenGenerator() {
        // utility class
    }
}
