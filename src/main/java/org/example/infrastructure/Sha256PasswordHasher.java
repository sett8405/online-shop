package org.example.infrastructure;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import org.example.service.port.PasswordHasher;

/**
 * Hashes passwords with SHA-256 and a random 16-byte salt.
 * The stored form is {@code base64(salt) + ":" + base64(sha256(base64(salt) + password))}.
 */
public class Sha256PasswordHasher implements PasswordHasher {

    private static final int SALT_BYTES = 16;
    private static final String HASH_SEPARATOR = ":";
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public String hash(String password) {
        if (password == null) {
            throw new IllegalArgumentException("Password is required.");
        }
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        String encodedSalt = Base64.getEncoder().encodeToString(salt);
        return encodedSalt + HASH_SEPARATOR + sha256(encodedSalt + password);
    }

    @Override
    public boolean matches(String password, String storedHash) {
        if (password == null || storedHash == null) {
            return false;
        }
        String[] parts = storedHash.split(HASH_SEPARATOR, 2);
        return parts.length == 2 && parts[1].equals(sha256(parts[0] + password));
    }

    private static String sha256(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available.", e);
        }
    }
}
