package org.example.model;

/**
 * Represents the state of an order.
 * DRAFT: created, no shipping address yet.
 * AWAITING_PAYMENT: shipping address chosen, ready to be paid.
 * PAID: payment confirmed.
 */
public enum OrderStatus {
    DRAFT,
    AWAITING_PAYMENT,
    PAID
}
