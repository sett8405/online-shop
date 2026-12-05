package org.example.service;

import java.time.LocalDateTime;
import org.example.model.Product;
import org.example.model.StockChange;
import org.example.model.StockChangeType;

/**
 * Creates a valid stock change for a product without applying it. Used by inventory
 * management and by product editing, so the stock rules are written once.
 */
final class StockChangeFactory {

    private StockChangeFactory() {
    }

    /**
     * @throws IllegalArgumentException if the stock would become negative or overflow
     */
    static StockChange create(Product product, StockChangeType type, int amount,
                              String actorId) {
        int before = product.stock();
        int after;
        try {
            after = type == StockChangeType.INCREASE
                    ? Math.addExact(before, amount)
                    : Math.subtractExact(before, amount);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Stock is too large.", e);
        }
        if (after < 0) {
            throw new IllegalArgumentException(
                    "Not enough stock: only " + before + " left for " + product.name() + ".");
        }
        String id = product.id() + "-S" + (product.stockHistory().size() + 1);
        return new StockChange(id, product.id(), type, amount, before, after, actorId,
                LocalDateTime.now());
    }
}
