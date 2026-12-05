package org.example.service.port;

import java.util.Optional;
import org.example.model.Cart;

/**
 * Stores at most one cart per customer. The saved instances themselves are kept.
 */
public interface CartRepository {

    /**
     * Saves the cart of its owner, replacing the owner's previous cart.
     */
    void save(Cart cart);

    Optional<Cart> findByOwnerId(String customerId);

    int count();
}
