package org.example.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.example.model.AddressDetails;
import org.example.model.Email;
import org.example.model.PhoneNumber;
import org.example.model.SavedAddress;
import org.example.model.User;
import org.example.model.UserRole;

/**
 * Manages accounts, the login session, profiles, password recovery and saved addresses.
 * Users are stored in memory; the logged-in user is the current session.
 */
public class UserService {

    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final Duration RESET_CODE_VALIDITY = Duration.ofMinutes(5);
    private static final int RESET_CODE_BOUND = 1_000_000;
    private static final int SALT_BYTES = 16;
    private static final String HASH_SEPARATOR = ":";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final Map<String, User> users;
    private Optional<String> currentUserId;
    private final Map<String, String> resetCodes;
    private final Map<String, Instant> resetExpiry;

    public UserService() {
        this.users = new LinkedHashMap<>();
        this.currentUserId = Optional.empty();
        this.resetCodes = new LinkedHashMap<>();
        this.resetExpiry = new LinkedHashMap<>();
    }

    /**
     * Creates a customer account. The new user is not logged in automatically.
     *
     * @throws IllegalArgumentException if no contact is given, a contact is invalid or already
     *                                  registered, or the password is too short
     */
    public ProfileView register(Optional<String> email, Optional<String> phone, String password) {
        return createAccount(email, phone, password, UserRole.CUSTOMER);
    }

    /**
     * Creates an admin account. Used by {@code Main} to create the initial data.
     */
    public ProfileView registerAdmin(Optional<String> email, Optional<String> phone,
                                     String password) {
        return createAccount(email, phone, password, UserRole.ADMIN);
    }

    /**
     * Logs in with an e-mail or a mobile number and the password.
     *
     * @throws IllegalArgumentException if a value is empty or the credentials are wrong
     * @throws IllegalStateException    if somebody is already logged in
     */
    public ProfileView login(String identifier, String password) {
        if (currentUserId.isPresent()) {
            throw new IllegalStateException("Please log out first.");
        }
        if (isBlank(identifier) || isBlank(password)) {
            throw new IllegalArgumentException("Login identifier and password are required.");
        }
        Optional<User> user = findByIdentifier(identifier);
        if (user.isEmpty() || !passwordMatches(password, user.get().passwordHash())) {
            throw new IllegalArgumentException("Login information is incorrect.");
        }
        currentUserId = Optional.of(user.get().id());
        return toView(user.get());
    }

    /**
     * Ends the current session.
     *
     * @throws IllegalStateException if nobody is logged in
     */
    public void logout() {
        requireCurrentUser();
        currentUserId = Optional.empty();
    }

    /**
     * Returns the profile of the logged-in user (without the password).
     *
     * @throws IllegalStateException if nobody is logged in
     */
    public ProfileView getProfile() {
        return toView(requireCurrentUser());
    }

    /**
     * Updates the name and the contact information of the logged-in user.
     *
     * @throws IllegalArgumentException if a value is invalid or a contact belongs to another user
     */
    public void updateProfile(String name, Optional<String> email, Optional<String> phone) {
        User user = requireCurrentUser();
        Optional<Email> newEmail = email.filter(text -> !text.isBlank()).map(Email::new);
        Optional<PhoneNumber> newPhone =
                phone.filter(text -> !text.isBlank()).map(PhoneNumber::new);
        requireUniqueContact(newEmail, newPhone, user.id());
        user.updateProfile(name, newEmail, newPhone);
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
        User user = findByIdentifier(identifier)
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
        User user = findByIdentifier(identifier)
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
        user.changePasswordHash(hashPassword(newPassword));
        forgetResetCode(user.id());
    }

    /**
     * Adds an address to the logged-in customer and returns a copy of it.
     */
    public SavedAddress addAddress(AddressDetails details, Optional<String> title,
                                   boolean makeDefault) {
        User customer = requireCustomer();
        SavedAddress address = new SavedAddress(nextAddressId(customer), details, title);
        customer.addAddress(address, makeDefault);
        return customer.addresses().get(address.id());
    }

    /**
     * Edits one of the logged-in customer's addresses. Orders that already use the old
     * address keep their own copy, so they do not change.
     */
    public void updateAddress(String id, AddressDetails details, Optional<String> title,
                              boolean makeDefault) {
        requireCustomer().updateAddress(id, details, title, makeDefault);
    }

    public void deleteAddress(String id) {
        requireCustomer().removeAddress(id);
    }

    /**
     * Returns copies of the logged-in customer's addresses.
     */
    public List<SavedAddress> getAddresses() {
        return new ArrayList<>(requireCustomer().addresses().values());
    }

    /**
     * Returns the id of the logged-in customer.
     *
     * @throws IllegalStateException if nobody is logged in or the user is not a customer
     */
    public String requireCustomerId() {
        return requireCustomer().id();
    }

    /**
     * Returns the id of the logged-in admin.
     *
     * @throws IllegalStateException if nobody is logged in or the user is not an admin
     */
    public String requireAdminId() {
        User user = requireCurrentUser();
        if (user.role() != UserRole.ADMIN) {
            throw new IllegalStateException("Only an admin can do this.");
        }
        return user.id();
    }

    private ProfileView createAccount(Optional<String> email, Optional<String> phone,
                                      String password, UserRole role) {
        Optional<Email> newEmail = email.filter(text -> !text.isBlank()).map(Email::new);
        Optional<PhoneNumber> newPhone =
                phone.filter(text -> !text.isBlank()).map(PhoneNumber::new);
        if (newEmail.isEmpty() && newPhone.isEmpty()) {
            throw new IllegalArgumentException("An e-mail or a mobile number is required.");
        }
        requireUniqueContact(newEmail, newPhone, "");
        String id = "U-" + (users.size() + 1);
        User user = new User(id, Optional.empty(), newEmail, newPhone, hashPassword(password),
                role, LocalDateTime.now());
        users.put(id, user);
        return toView(user);
    }

    private User requireCurrentUser() {
        if (currentUserId.isEmpty()) {
            throw new IllegalStateException("Please log in first.");
        }
        return users.get(currentUserId.get());
    }

    private User requireCustomer() {
        User user = requireCurrentUser();
        if (user.role() != UserRole.CUSTOMER) {
            throw new IllegalStateException("Only a customer can do this.");
        }
        return user;
    }

    private Optional<User> findByIdentifier(String identifier) {
        if (isBlank(identifier)) {
            return Optional.empty();
        }
        String text = identifier.trim();
        for (User user : users.values()) {
            boolean emailMatches = user.email().isPresent()
                    && user.email().get().value().equalsIgnoreCase(text);
            boolean phoneMatches = user.phone().isPresent()
                    && user.phone().get().value().equals(text);
            if (emailMatches || phoneMatches) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    private void requireUniqueContact(Optional<Email> email, Optional<PhoneNumber> phone,
                                      String exceptUserId) {
        for (User user : users.values()) {
            if (user.id().equals(exceptUserId)) {
                continue;
            }
            if (email.isPresent() && email.equals(user.email())) {
                throw new IllegalArgumentException("This e-mail is already registered.");
            }
            if (phone.isPresent() && phone.equals(user.phone())) {
                throw new IllegalArgumentException("This mobile number is already registered.");
            }
        }
    }

    private String nextAddressId(User customer) {
        Map<String, SavedAddress> addresses = customer.addresses();
        int number = addresses.size() + 1;
        while (addresses.containsKey("A-" + number)) {
            number++;
        }
        return "A-" + number;
    }

    private void forgetResetCode(String userId) {
        resetCodes.remove(userId);
        resetExpiry.remove(userId);
    }

    private static String hashPassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        String encodedSalt = Base64.getEncoder().encodeToString(salt);
        return encodedSalt + HASH_SEPARATOR + sha256(encodedSalt + password);
    }

    private static boolean passwordMatches(String password, String storedHash) {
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

    private static ProfileView toView(User user) {
        return new ProfileView(user.id(), user.fullName(), user.email(), user.phone(),
                user.role());
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
