package org.example.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The shopping cart of one customer.
 *
 * <p>Abstraction function: the cart contains {@code items.get(p).quantity()} of each product
 * {@code p} in {@code items.keySet()}, and none of any other product.
 *
 * <p>Rep invariant: for every entry {@code (key, item)} of {@code items},
 * {@code item.productId().equals(key)}; quantities are positive because of {@link Quantity}.
 */
public final class Cart {

    private final String id;
    private final String ownerId;
    private final Map<String, CartItem> items;

    public Cart(String id, String ownerId) {
        if (id == null || id.isBlank() || ownerId == null || ownerId.isBlank()) {
            throw new IllegalArgumentException("Cart id and owner id are required.");
        }
        this.id = id;
        this.ownerId = ownerId;
        this.items = new LinkedHashMap<>();
    }

    /**
     * Adds {@code amount} of a product. If the product is already in the cart,
     * its quantity is increased.
     */
    public void add(String productId, Quantity amount) {
        CartItem current = items.get(productId);
        if (current == null) {
            items.put(productId, new CartItem(productId, amount));
        } else {
            items.put(productId, current.withQuantity(current.quantity().plus(amount)));
        }
    }

    /**
     * Sets the quantity of a product that is already in the cart.
     *
     * @throws IllegalArgumentException if the product is not in the cart
     */
    public void changeQuantity(String productId, Quantity quantity) {
        CartItem current = getItemOrThrow(productId);
        items.put(productId, current.withQuantity(quantity));
    }

    /**
     * Removes a product from the cart.
     *
     * @throws IllegalArgumentException if the product is not in the cart
     */
    public void remove(String productId) {
        getItemOrThrow(productId);
        items.remove(productId);
    }

    public void clear() {
        items.clear();
    }

    /**
     * Returns how many of the product are in the cart (0 if it is not in the cart).
     */
    public int quantityOf(String productId) {
        CartItem item = items.get(productId);
        return item == null ? 0 : item.quantity().value();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public String id() {
        return id;
    }

    public String ownerId() {
        return ownerId;
    }

    /**
     * Returns an independent copy of the cart items, keyed by product id.
     */
    public Map<String, CartItem> items() {
        return new LinkedHashMap<>(items);
    }

    private CartItem getItemOrThrow(String productId) {
        CartItem item = items.get(productId);
        if (item == null) {
            throw new IllegalArgumentException("Product is not in the cart: " + productId);
        }
        return item;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Cart)) {
            return false;
        }
        return id.equals(((Cart) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
