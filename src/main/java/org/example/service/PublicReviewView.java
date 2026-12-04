package org.example.service;

import java.time.LocalDateTime;

/**
 * A review as it is shown to everybody: it has no personal information about the author.
 */
public final class PublicReviewView {

    private final String id;
    private final String publicAuthor;
    private final String text;
    private final LocalDateTime createdAt;

    public PublicReviewView(String id, String publicAuthor, String text, LocalDateTime createdAt) {
        this.id = id;
        this.publicAuthor = publicAuthor;
        this.text = text;
        this.createdAt = createdAt;
    }

    public String id() {
        return id;
    }

    public String publicAuthor() {
        return publicAuthor;
    }

    public String text() {
        return text;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }
}
