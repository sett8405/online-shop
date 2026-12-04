package org.example.model;

import java.util.Objects;

/**
 * An immutable order line. It keeps the product name and unit price as they were when the
 * order was created, so later product changes do not affect the order.
 */
public final class OrderItem {

    private final String productId;
    private final String productName;
    private final Money unitPrice;
    private final Quantity quantity;

    public OrderItem(String productId, String productName, Money unitPrice, Quantity quantity) {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Product id is required.");
        }
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name is required.");
        }
        if (unitPrice == null || quantity == null) {
            throw new IllegalArgumentException("Unit price and quantity are required.");
        }
        this.productId = productId;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    /**
     * Returns unit price multiplied by quantity.
     */
    public Money subtotal() {
        return unitPrice.multiply(quantity.value());
    }

    public String productId() {
        return productId;
    }

    public String productName() {
        return productName;
    }

    public Money unitPrice() {
        return unitPrice;
    }

    public Quantity quantity() {
        return quantity;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof OrderItem)) {
            return false;
        }
        OrderItem that = (OrderItem) other;
        return productId.equals(that.productId)
                && productName.equals(that.productName)
                && unitPrice.equals(that.unitPrice)
                && quantity.equals(that.quantity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId, productName, unitPrice, quantity);
    }
}
