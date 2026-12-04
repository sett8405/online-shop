package org.example.model;

/**
 * Represents the state of one payment attempt.
 */
public enum PaymentStatus {
    INITIATED,
    FAILED,
    NOT_CONFIRMED,
    CONFIRMED
}
