package org.example.service.port;

import java.util.List;
import java.util.Optional;
import org.example.model.User;

/**
 * Stores user accounts.
 *
 * <p>Contract: the repository keeps the saved instances themselves (not copies), so a service
 * can change a user through the user's own methods. {@code find...} methods never throw for a
 * missing user; they return an empty value. {@link #findAll()} keeps the order of saving.
 */
public interface UserRepository {

    /**
     * Saves a new user or replaces the user with the same id.
     */
    void save(User user);

    Optional<User> findById(String id);

    /**
     * Returns the user whose e-mail (ignoring case) or mobile number equals the trimmed
     * {@code identifier}. A blank identifier finds nobody.
     */
    Optional<User> findByIdentifier(String identifier);

    List<User> findAll();

    int count();
}
