package org.example.service;

import java.util.Optional;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.PasswordHasher;
import org.example.service.port.UserRepository;

/**
 * Manages the login session: log in, log out and who is logged in now. Other services see it
 * only through {@link CurrentUserProvider}.
 */
public class AuthenticationService implements CurrentUserProvider {

    private final UserRepository users;
    private final PasswordHasher hasher;
    private Optional<String> currentUserId;

    public AuthenticationService(UserRepository users, PasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
        this.currentUserId = Optional.empty();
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
        Optional<User> user = users.findByIdentifier(identifier);
        if (user.isEmpty() || !hasher.matches(password, user.get().passwordHash())) {
            throw new IllegalArgumentException("Login information is incorrect.");
        }
        currentUserId = Optional.of(user.get().id());
        return ProfileView.of(user.get());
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
     * Returns the profile of the logged-in user, or an empty value for a guest.
     */
    public Optional<ProfileView> currentProfile() {
        return currentUserId.flatMap(users::findById).map(ProfileView::of);
    }

    @Override
    public String requireUserId() {
        return requireCurrentUser().id();
    }

    @Override
    public String requireCustomerId() {
        return requireRole(UserRole.CUSTOMER, "Only a customer can do this.");
    }

    @Override
    public String requireAdminId() {
        return requireRole(UserRole.ADMIN, "Only an admin can do this.");
    }

    private String requireRole(UserRole role, String message) {
        User user = requireCurrentUser();
        if (user.role() != role) {
            throw new IllegalStateException(message);
        }
        return user.id();
    }

    private User requireCurrentUser() {
        return currentUserId.flatMap(users::findById)
                .orElseThrow(() -> new IllegalStateException("Please log in first."));
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
