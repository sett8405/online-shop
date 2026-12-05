package org.example.infrastructure;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.example.model.Cart;
import org.example.service.port.CartRepository;

/**
 * Keeps one cart per customer in memory.
 */
public class InMemoryCartRepository implements CartRepository {

    private final Map<String, Cart> cartsByOwner = new LinkedHashMap<>();

    @Override
    public void save(Cart cart) {
        cartsByOwner.put(cart.ownerId(), cart);
    }

    @Override
    public Optional<Cart> findByOwnerId(String customerId) {
        return Optional.ofNullable(cartsByOwner.get(customerId));
    }

    @Override
    public int count() {
        return cartsByOwner.size();
    }
}
