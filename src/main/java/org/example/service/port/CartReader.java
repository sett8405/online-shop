package org.example.service.port;

import org.example.model.Cart;

/**
 * The only cart operation that checkout needs (ISP).
 */
public interface CartReader {

    /**
     * Returns a copy of the logged-in customer's cart.
     *
     * @throws IllegalStateException if the logged-in user is not a customer
     */
    Cart getCart();
}
