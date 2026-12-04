package org.example.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Immutable recipient and postal information of an address.
 */
public final class AddressDetails {

    private static final Pattern POSTAL_CODE_PATTERN = Pattern.compile("^\\d{10}$");

    private final String recipientName;
    private final PhoneNumber phone;
    private final String country;
    private final String city;
    private final String addressLine;
    private final String postalCode;

    /**
     * Creates address details.
     *
     * @throws IllegalArgumentException if a text field is blank, {@code phone} is null,
     *                                  or {@code postalCode} is not 10 digits
     */
    public AddressDetails(String recipientName, PhoneNumber phone, String country, String city,
                          String addressLine, String postalCode) {
        this.recipientName = requireText(recipientName, "Recipient name");
        if (phone == null) {
            throw new IllegalArgumentException("Recipient phone is required.");
        }
        this.phone = phone;
        this.country = requireText(country, "Country");
        this.city = requireText(city, "City");
        this.addressLine = requireText(addressLine, "Address line");
        String code = requireText(postalCode, "Postal code");
        if (!POSTAL_CODE_PATTERN.matcher(code).matches()) {
            throw new IllegalArgumentException("Postal code must be exactly 10 digits.");
        }
        this.postalCode = code;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }

    public String recipientName() {
        return recipientName;
    }

    public PhoneNumber phone() {
        return phone;
    }

    public String country() {
        return country;
    }

    public String city() {
        return city;
    }

    public String addressLine() {
        return addressLine;
    }

    public String postalCode() {
        return postalCode;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AddressDetails)) {
            return false;
        }
        AddressDetails that = (AddressDetails) other;
        return recipientName.equals(that.recipientName)
                && phone.equals(that.phone)
                && country.equals(that.country)
                && city.equals(that.city)
                && addressLine.equals(that.addressLine)
                && postalCode.equals(that.postalCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recipientName, phone, country, city, addressLine, postalCode);
    }

    @Override
    public String toString() {
        return recipientName + " (" + phone + "), " + addressLine + ", " + city + ", " + country
                + ", postal code " + postalCode;
    }
}
