package org.example.model;

/**
 * An immutable product category.
 */
public final class Category {

    private final String id;
    private final String name;
    private final boolean active;

    public Category(String id, String name, boolean active) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Category id is required.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name is required.");
        }
        this.id = id;
        this.name = name.trim();
        this.active = active;
    }

    public boolean isActive() {
        return active;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Category)) {
            return false;
        }
        return id.equals(((Category) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
