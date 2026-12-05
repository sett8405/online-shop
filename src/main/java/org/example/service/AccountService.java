package org.example.service;

import java.time.LocalDateTime;
import java.util.Optional;
import org.example.model.Email;
import org.example.model.PhoneNumber;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.PasswordHasher;
import org.example.service.port.UserRepository;

/**
 * Creates accounts and manages the profile of the logged-in user.
 */
public class AccountService {

    private final UserRepository users;
    private final PasswordHasher hasher;
    private final CurrentUserProvider currentUser;

    public AccountService(UserRepository users, PasswordHasher hasher,
                          CurrentUserProvider currentUser) {
        this.users = users;
        this.hasher = hasher;
        this.currentUser = currentUser;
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
     * Returns the profile of the logged-in user (without the password).
     *
     * @throws IllegalStateException if nobody is logged in
     */
    public ProfileView getProfile() {
        return ProfileView.of(requireCurrentUser());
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

    private ProfileView createAccount(Optional<String> email, Optional<String> phone,
                                      String password, UserRole role) {
        Optional<Email> newEmail = email.filter(text -> !text.isBlank()).map(Email::new);
        Optional<PhoneNumber> newPhone =
                phone.filter(text -> !text.isBlank()).map(PhoneNumber::new);
        if (newEmail.isEmpty() && newPhone.isEmpty()) {
            throw new IllegalArgumentException("An e-mail or a mobile number is required.");
        }
        requireUniqueContact(newEmail, newPhone, "");
        PasswordPolicy.requireValid(password);
        String id = "U-" + (users.count() + 1);
        User user = new User(id, Optional.empty(), newEmail, newPhone, hasher.hash(password),
                role, LocalDateTime.now());
        users.save(user);
        return ProfileView.of(user);
    }

    private User requireCurrentUser() {
        String id = currentUser.requireUserId();
        return users.findById(id)
                .orElseThrow(() -> new IllegalStateException("Please log in first."));
    }

    private void requireUniqueContact(Optional<Email> email, Optional<PhoneNumber> phone,
                                      String exceptUserId) {
        for (User user : users.findAll()) {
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
}
