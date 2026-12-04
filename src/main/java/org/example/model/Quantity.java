package org.example.model;

/**
 * An immutable, positive whole number of items.
 */
public final class Quantity {

    private static final int MIN_VALUE = 1;

    private final int value;

    /**
     * Creates a quantity.
     *
     * @throws IllegalArgumentException if {@code value} is less than 1
     */
    public Quantity(int value) {
        if (value < MIN_VALUE) {
            throw new IllegalArgumentException("Quantity must be at least " + MIN_VALUE + ".");
        }
        this.value = value;
    }

    /**
     * Returns the sum of this quantity and {@code other}.
     *
     * @throws ArithmeticException if the sum does not fit in an int
     */
    public Quantity plus(Quantity other) {
        return new Quantity(Math.addExact(value, other.value));
    }

    public int value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Quantity)) {
            return false;
        }
        return value == ((Quantity) other).value;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(value);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
