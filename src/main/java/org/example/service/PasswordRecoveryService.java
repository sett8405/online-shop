package org.example.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.example.model.User;
import org.example.service.port.PasswordHasher;
import org.example.service.port.UserRepository;

/**
 * Lets a user who forgot the password set a new one with a one-time recovery code.
 */
public class PasswordRecoveryService {

    private static final Duration RESET_CODE_VALIDITY = Duration.ofMinutes(5);
    private static final int RESET_CODE_BOUND = 1_000_000;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository users;
    private final PasswordHasher hasher;
    private final Map<String, String> resetCodes;
    private final Map<String, Instant> resetExpiry;

    public PasswordRecoveryService(UserRepository users, PasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
        this.resetCodes = new LinkedHashMap<>();
        this.resetExpiry = new LinkedHashMap<>();
    }

    /**
     * Creates a one-time recovery code for the account with this e-mail or mobile number.
     * The code is valid for five minutes. Sending the code is simulated: the code is returned
     * so the CLI can show it as the simulated message.
     *
     * @return the recovery code
     * @throws IllegalArgumentException if no account has this e-mail or mobile number
     */
    public String requestPasswordRecovery(String identifier) {
        User user = users.findByIdentifier(identifier)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No account is registered with this e-mail or mobile number."));
        String code = String.format("%06d", RANDOM.nextInt(RESET_CODE_BOUND));
        resetCodes.put(user.id(), code);
        resetExpiry.put(user.id(), Instant.now().plus(RESET_CODE_VALIDITY));
        return code;
    }

    /**
     * Sets a new password if {@code code} is the valid, unexpired recovery code of the account.
     * A code can be used only once.
     *
     * @throws IllegalArgumentException if the account, the code or the new password is invalid
     */
    public void resetPassword(String identifier, String code, String newPassword) {
        User user = users.findByIdentifier(identifier)
                .orElseThrow(() -> new IllegalArgumentException("Account not found."));
        String expectedCode = resetCodes.get(user.id());
        Instant expiry = resetExpiry.get(user.id());
        if (expectedCode == null || expiry == null) {
            throw new IllegalArgumentException("Please request a recovery code first.");
        }
        if (Instant.now().isAfter(expiry)) {
            forgetResetCode(user.id());
            throw new IllegalArgumentException("The recovery code has expired.");
        }
        if (!expectedCode.equals(code)) {
            throw new IllegalArgumentException("The recovery code is incorrect.");
        }
        PasswordPolicy.requireValid(newPassword);
        user.changePasswordHash(hasher.hash(newPassword));
        forgetResetCode(user.id());
    }

    private void forgetResetCode(String userId) {
        resetCodes.remove(userId);
        resetExpiry.remove(userId);
    }
}
