package org.example.model;

import java.time.LocalDateTime;

/**
 * An immutable record of one change in a product's stock.
 *
 * <p>Rep invariant: {@code amount > 0}, {@code before >= 0}, {@code after >= 0}, and
 * {@code after == before + amount} for INCREASE or {@code after == before - amount}
 * for DECREASE and SALE.
 */
public final class StockChange {

    private final String id;
    private final String productId;
    private final StockChangeType type;
    private final int amount;
    private final int before;
    private final int after;
    private final String actorId;
    private final LocalDateTime changedAt;

    /**
     * Creates a stock change record.
     *
     * @throws IllegalArgumentException if a value is missing or the numbers are inconsistent
     */
    public StockChange(String id, String productId, StockChangeType type, int amount, int before,
                       int after, String actorId, LocalDateTime changedAt) {
        if (id == null || productId == null || type == null || actorId == null
                || changedAt == null) {
            throw new IllegalArgumentException("All stock change fields are required.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Stock change amount must be positive.");
        }
        if (before < 0 || after < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        long expectedAfter = type == StockChangeType.INCREASE
                ? (long) before + amount
                : (long) before - amount;
        if (after != expectedAfter) {
            throw new IllegalArgumentException("Stock change numbers are inconsistent.");
        }
        this.id = id;
        this.productId = productId;
        this.type = type;
        this.amount = amount;
        this.before = before;
        this.after = after;
        this.actorId = actorId;
        this.changedAt = changedAt;
    }

    public String id() {
        return id;
    }

    public String productId() {
        return productId;
    }

    public StockChangeType type() {
        return type;
    }

    public int amount() {
        return amount;
    }

    public int before() {
        return before;
    }

    public int after() {
        return after;
    }

    public String actorId() {
        return actorId;
    }

    public LocalDateTime changedAt() {
        return changedAt;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof StockChange)) {
            return false;
        }
        return id.equals(((StockChange) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
