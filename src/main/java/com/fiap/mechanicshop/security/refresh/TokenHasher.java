package com.fiap.mechanicshop.security.refresh;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

/**
 * Utility class for hashing token values before persistence.
 *
 * <p>This class provides a SHA-256 hashing function typically used to store only a hashed version
 * of refresh tokens in the database (instead of storing raw token values).</p>
 *
 * <p><b>Security note:</b> Hashing refresh tokens mitigates the impact of database leaks, since
 * an attacker cannot directly use the stored token hash to authenticate.</p>
 */
public final class TokenHasher {

    /**
     * Hashes the given value using SHA-256 and returns a lowercase hex string.
     *
     * @param value the raw token (or any string) to hash
     * @return the SHA-256 hash as a hex string
     * @throws IllegalStateException if the hashing algorithm is not available or hashing fails
     */
    public static String sha256(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to hash token", e);
        }
    }
}
