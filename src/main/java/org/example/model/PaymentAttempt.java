package org.example.model;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * One attempt to pay an order. A retry is a new attempt.
 */
public final class PaymentAttempt {

    private final String id;
    private final String orderId;
    private final Money amount;
    private PaymentStatus status;
    private Optional<PaymentResult> result;
    private final LocalDateTime createdAt;
    private Optional<LocalDateTime> completedAt;

    /**
     * Creates an INITIATED attempt.
     */
    public PaymentAttempt(String id, String orderId, Money amount, LocalDateTime createdAt) {
        if (id == null || orderId == null || amount == null || createdAt == null) {
            throw new IllegalArgumentException("All payment attempt fields are required.");
        }
        this.id = id;
        this.orderId = orderId;
        this.amount = amount;
        this.status = PaymentStatus.INITIATED;
        this.result = Optional.empty();
        this.createdAt = createdAt;
        this.completedAt = Optional.empty();
    }

    /**
     * Records the gateway result. The status becomes FAILED if the gateway reports failure,
     * CONFIRMED if it reports success and {@code verified} is true, and NOT_CONFIRMED otherwise.
     *
     * @throws IllegalStateException    if a result has already been recorded
     * @throws IllegalArgumentException if {@code result} belongs to another attempt
     */
    public void recordResult(PaymentResult result, boolean verified, LocalDateTime now) {
        if (status != PaymentStatus.INITIATED) {
            throw new IllegalStateException("Payment " + id + " already has a result.");
        }
        if (result == null || now == null) {
            throw new IllegalArgumentException("Payment result and time are required.");
        }
        if (!result.paymentId().equals(id)) {
            throw new IllegalArgumentException("Payment result belongs to another payment.");
        }
        if (!result.successful()) {
            status = PaymentStatus.FAILED;
        } else if (verified) {
            status = PaymentStatus.CONFIRMED;
        } else {
            status = PaymentStatus.NOT_CONFIRMED;
        }
        this.result = Optional.of(result);
        this.completedAt = Optional.of(now);
    }

    public String id() {
        return id;
    }

    public String orderId() {
        return orderId;
    }

    public Money amount() {
        return amount;
    }

    public PaymentStatus status() {
        return status;
    }

    public Optional<PaymentResult> result() {
        return result;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }

    public Optional<LocalDateTime> completedAt() {
        return completedAt;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PaymentAttempt)) {
            return false;
        }
        return id.equals(((PaymentAttempt) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
