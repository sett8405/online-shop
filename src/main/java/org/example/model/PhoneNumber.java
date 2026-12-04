package org.example.model;

import java.util.regex.Pattern;

/**
 * An immutable, valid phone number made of 8 to 15 digits (an optional leading "+" is allowed).
 */
public final class PhoneNumber {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?\\d{8,15}$");

    private final String value;

    /**
     * Creates a phone number.
     *
     * @throws IllegalArgumentException if {@code value} is not a valid phone number
     */
    public PhoneNumber(String value) {
        if (value == null || !PHONE_PATTERN.matcher(value.trim()).matches()) {
            throw new IllegalArgumentException("Invalid phone number: " + value);
        }
        this.value = value.trim();
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PhoneNumber)) {
            return false;
        }
        return value.equals(((PhoneNumber) other).value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
