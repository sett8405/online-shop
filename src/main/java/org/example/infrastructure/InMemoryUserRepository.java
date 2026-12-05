package org.example.infrastructure;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.example.model.User;
import org.example.service.port.UserRepository;

/**
 * Keeps users in memory, in the order they were saved.
 */
public class InMemoryUserRepository implements UserRepository {

    private final Map<String, User> users = new LinkedHashMap<>();

    @Override
    public void save(User user) {
        users.put(user.id(), user);
    }

    @Override
    public Optional<User> findById(String id) {
        return Optional.ofNullable(users.get(id));
    }

    @Override
    public Optional<User> findByIdentifier(String identifier) {
        if (identifier == null || identifier.isBlank()) {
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

    @Override
    public List<User> findAll() {
        return new ArrayList<>(users.values());
    }

    @Override
    public int count() {
        return users.size();
    }
}
