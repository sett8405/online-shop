package org.example.model;

import java.util.Objects;

/**
 * An immutable cart line: a product id and how many of it are in the cart.
 */
public final class CartItem {

    private final String productId;
    private final Quantity quantity;

    public CartItem(String productId, Quantity quantity) {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Product id is required.");
        }
        if (quantity == null) {
            throw new IllegalArgumentException("Quantity is required.");
        }
        this.productId = productId;
        this.quantity = quantity;
    }

    /**
     * Returns a new cart item for the same product with {@code quantity}.
     */
    public CartItem withQuantity(Quantity quantity) {
        return new CartItem(productId, quantity);
    }

    public String productId() {
        return productId;
    }

    public Quantity quantity() {
        return quantity;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CartItem)) {
            return false;
        }
        CartItem that = (CartItem) other;
        return productId.equals(that.productId) && quantity.equals(that.quantity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId, quantity);
    }
}
