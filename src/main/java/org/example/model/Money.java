package org.example.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * An immutable, non-negative amount of money.
 */
public final class Money {

    private final BigDecimal amount;

    /**
     * Creates an amount of money.
     *
     * @param amount the value; must not be null or negative
     * @throws IllegalArgumentException if {@code amount} is null or negative
     */
    public Money(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount is required.");
        }
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Amount cannot be negative.");
        }
        this.amount = amount;
    }

    public Money add(Money other) {
        return new Money(amount.add(other.amount));
    }

    /**
     * Returns this amount multiplied by {@code quantity}.
     *
     * @throws IllegalArgumentException if {@code quantity} is negative
     */
    public Money multiply(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        return new Money(amount.multiply(BigDecimal.valueOf(quantity)));
    }

    public int compareTo(Money other) {
        return amount.compareTo(other.amount);
    }

    public BigDecimal amount() {
        return amount;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Money)) {
            return false;
        }
        return amount.compareTo(((Money) other).amount) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount.stripTrailingZeros());
    }

    @Override
    public String toString() {
        return amount.toPlainString();
    }
}
