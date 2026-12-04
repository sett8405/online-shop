package org.example.model;

import java.util.regex.Pattern;

/**
 * An immutable, valid e-mail address stored in lower case.
 */
public final class Email {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$");

    private final String value;

    /**
     * Creates an e-mail address.
     *
     * @throws IllegalArgumentException if {@code value} is not a valid e-mail address
     */
    public Email(String value) {
        if (value == null || !EMAIL_PATTERN.matcher(value.trim()).matches()) {
            throw new IllegalArgumentException("Invalid e-mail address: " + value);
        }
        this.value = value.trim().toLowerCase();
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Email)) {
            return false;
        }
        return value.equals(((Email) other).value);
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
