package org.example.service;

/**
 * The rule that a new password must follow. Kept apart from hashing, because the rule and the
 * hashing algorithm change for different reasons (SRP).
 */
final class PasswordPolicy {

    static final int MIN_PASSWORD_LENGTH = 8;

    private PasswordPolicy() {
    }

    /**
     * @throws IllegalArgumentException if the password is missing or too short
     */
    static void requireValid(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
    }
}
