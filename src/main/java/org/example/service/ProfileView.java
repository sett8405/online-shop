package org.example.service;

import java.util.Optional;
import org.example.model.Email;
import org.example.model.PhoneNumber;
import org.example.model.User;
import org.example.model.UserRole;

/**
 * A read-only view of a user's profile. It never contains the password or its hash.
 */
public final class ProfileView {

    private final String id;
    private final Optional<String> fullName;
    private final Optional<Email> email;
    private final Optional<PhoneNumber> phone;
    private final UserRole role;

    public ProfileView(String id, Optional<String> fullName, Optional<Email> email,
                       Optional<PhoneNumber> phone, UserRole role) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    /**
     * Builds the view of a user without its password hash.
     */
    static ProfileView of(User user) {
        return new ProfileView(user.id(), user.fullName(), user.email(), user.phone(),
                user.role());
    }

    public String id() {
        return id;
    }

    public Optional<String> fullName() {
        return fullName;
    }

    public Optional<Email> email() {
        return email;
    }

    public Optional<PhoneNumber> phone() {
        return phone;
    }

    public UserRole role() {
        return role;
    }
}
