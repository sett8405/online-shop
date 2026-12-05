package org.example.model;

import java.util.Optional;

/**
 * One of the addresses saved by a user. Its details and title can be edited; its id cannot.
 */
public final class SavedAddress {

    private final String id;
    private AddressDetails details;
    private Optional<String> title;

    public SavedAddress(String id, AddressDetails details, Optional<String> title) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Address id is required.");
        }
        this.id = id;
        setDetails(details, title);
    }

    /**
     * Replaces the details and the title of this address.
     *
     * @throws IllegalArgumentException if {@code details} or {@code title} is null
     */
    public void update(AddressDetails details, Optional<String> title) {
        setDetails(details, title);
    }

    private void setDetails(AddressDetails details, Optional<String> title) {
        if (details == null || title == null) {
            throw new IllegalArgumentException("Address details and title are required.");
        }
        this.details = details;
        this.title = title.map(String::trim).filter(text -> !text.isEmpty());
    }

    public String id() {
        return id;
    }

    public AddressDetails details() {
        return details;
    }

    public Optional<String> title() {
        return title;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SavedAddress)) {
            return false;
        }
        return id.equals(((SavedAddress) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
