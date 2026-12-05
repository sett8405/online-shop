package org.example.model;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * A user account (customer or admin) together with its saved addresses.
 *
 * <p>Rep invariant: at least one of {@code email} and {@code phone} is present;
 * {@code defaultAddressId}, when present, is a key of {@code addresses}
 * (so a user has at most one default address).
 */
public final class User {

    private final String id;
    private Optional<String> fullName;
    private Optional<Email> email;
    private Optional<PhoneNumber> phone;
    private String passwordHash;
    private UserRole role;
    private final LocalDateTime createdAt;
    private final Map<String, SavedAddress> addresses;
    private Optional<String> defaultAddressId;

    public User(String id, Optional<String> fullName, Optional<Email> email,
                Optional<PhoneNumber> phone, String passwordHash, UserRole role,
                LocalDateTime createdAt) {
        if (id == null || id.isBlank() || role == null || createdAt == null) {
            throw new IllegalArgumentException("Id, role and creation time are required.");
        }
        if (fullName == null) {
            throw new IllegalArgumentException("Full name must not be null.");
        }
        this.id = id;
        this.fullName = fullName;
        setContact(email, phone);
        setPasswordHash(passwordHash);
        this.role = role;
        this.createdAt = createdAt;
        this.addresses = new LinkedHashMap<>();
        this.defaultAddressId = Optional.empty();
    }

    /**
     * Replaces the name and the contact information.
     *
     * @throws IllegalArgumentException if {@code name} is blank or both contacts are empty
     */
    public void updateProfile(String name, Optional<Email> email, Optional<PhoneNumber> phone) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        setContact(email, phone);
        this.fullName = Optional.of(name.trim());
    }

    public void changePasswordHash(String hash) {
        setPasswordHash(hash);
    }

    private void setPasswordHash(String hash) {
        if (hash == null || hash.isBlank()) {
            throw new IllegalArgumentException("Password hash is required.");
        }
        this.passwordHash = hash;
    }

    /**
     * Adds {@code address}. The first address, or one added with {@code makeDefault},
     * becomes the default address.
     *
     * @throws IllegalArgumentException if an address with the same id already exists
     */
    public void addAddress(SavedAddress address, boolean makeDefault) {
        if (address == null) {
            throw new IllegalArgumentException("Address is required.");
        }
        if (addresses.containsKey(address.id())) {
            throw new IllegalArgumentException("Address already exists: " + address.id());
        }
        addresses.put(address.id(), copyOf(address));
        if (makeDefault || defaultAddressId.isEmpty()) {
            defaultAddressId = Optional.of(address.id());
        }
    }

    /**
     * Edits the address with {@code id}; with {@code makeDefault} it also becomes the default.
     *
     * @throws IllegalArgumentException if this user has no address with {@code id}
     */
    public void updateAddress(String id, AddressDetails details, Optional<String> title,
                              boolean makeDefault) {
        SavedAddress address = getAddressOrThrow(id);
        address.update(details, title);
        if (makeDefault) {
            defaultAddressId = Optional.of(id);
        }
    }

    /**
     * Removes the address with {@code id}. If it was the default, no address is default anymore.
     *
     * @throws IllegalArgumentException if this user has no address with {@code id}
     */
    public void removeAddress(String id) {
        getAddressOrThrow(id);
        addresses.remove(id);
        if (defaultAddressId.isPresent() && defaultAddressId.get().equals(id)) {
            defaultAddressId = Optional.empty();
        }
    }

    public String id() {
        return id;
    }

    public Optional<String> fullName() {
        return fullName;
    }

    public Optional<Email> email() {
        return email;
    }

    public Optional<PhoneNumber> phone() {
        return phone;
    }

    /**
     * Returns the stored password hash. It is used only for checking a password
     * and is never shown to the user.
     */
    public String passwordHash() {
        return passwordHash;
    }

    public UserRole role() {
        return role;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }

    /**
     * Returns an independent copy of the saved addresses, keyed by address id.
     */
    public Map<String, SavedAddress> addresses() {
        Map<String, SavedAddress> copy = new LinkedHashMap<>();
        for (SavedAddress address : addresses.values()) {
            copy.put(address.id(), copyOf(address));
        }
        return copy;
    }

    public Optional<String> defaultAddressId() {
        return defaultAddressId;
    }

    private void setContact(Optional<Email> email, Optional<PhoneNumber> phone) {
        if (email == null || phone == null) {
            throw new IllegalArgumentException("E-mail and phone must not be null.");
        }
        if (email.isEmpty() && phone.isEmpty()) {
            throw new IllegalArgumentException("An e-mail or a mobile number is required.");
        }
        this.email = email;
        this.phone = phone;
    }

    private SavedAddress getAddressOrThrow(String addressId) {
        SavedAddress address = addresses.get(addressId);
        if (address == null) {
            throw new IllegalArgumentException("Address not found: " + addressId);
        }
        return address;
    }

    private static SavedAddress copyOf(SavedAddress address) {
        return new SavedAddress(address.id(), address.details(), address.title());
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof User)) {
            return false;
        }
        return id.equals(((User) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
