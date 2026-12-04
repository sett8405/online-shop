package org.example.model;

import java.time.LocalDateTime;

/**
 * An immutable text review written by a customer about a product.
 */
public final class Review {

    public static final int MAX_TEXT_LENGTH = 1000;

    private final String id;
    private final String authorId;
    private final String text;
    private final LocalDateTime createdAt;

    /**
     * Creates a review.
     *
     * @throws IllegalArgumentException if {@code text} is blank or longer than
     *                                  {@link #MAX_TEXT_LENGTH} characters
     */
    public Review(String id, String authorId, String text, LocalDateTime createdAt) {
        if (id == null || authorId == null || createdAt == null) {
            throw new IllegalArgumentException("Review id, author and time are required.");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Review text must not be empty.");
        }
        if (text.trim().length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException(
                    "Review text must be at most " + MAX_TEXT_LENGTH + " characters.");
        }
        this.id = id;
        this.authorId = authorId;
        this.text = text.trim();
        this.createdAt = createdAt;
    }

    public String id() {
        return id;
    }

    public String authorId() {
        return authorId;
    }

    public String text() {
        return text;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Review)) {
            return false;
        }
        return id.equals(((Review) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
