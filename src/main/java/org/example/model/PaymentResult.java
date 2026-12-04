package org.example.model;

import java.util.Objects;
import java.util.Optional;

/**
 * The immutable result that the payment gateway announces for one payment attempt.
 */
public final class PaymentResult {

    private final String paymentId;
    private final Optional<String> transactionId;
    private final Money paidAmount;
    private final boolean successful;
    private final String message;

    public PaymentResult(String paymentId, Optional<String> transactionId, Money paidAmount,
                         boolean successful, String message) {
        if (paymentId == null || paymentId.isBlank()) {
            throw new IllegalArgumentException("Payment id is required.");
        }
        if (transactionId == null || paidAmount == null) {
            throw new IllegalArgumentException("Transaction id and paid amount are required.");
        }
        this.paymentId = paymentId;
        this.transactionId = transactionId;
        this.paidAmount = paidAmount;
        this.successful = successful;
        this.message = message == null ? "" : message;
    }

    public String paymentId() {
        return paymentId;
    }

    public Optional<String> transactionId() {
        return transactionId;
    }

    public Money paidAmount() {
        return paidAmount;
    }

    public boolean successful() {
        return successful;
    }

    public String message() {
        return message;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PaymentResult)) {
            return false;
        }
        PaymentResult that = (PaymentResult) other;
        return successful == that.successful
                && paymentId.equals(that.paymentId)
                && transactionId.equals(that.transactionId)
                && paidAmount.equals(that.paidAmount)
                && message.equals(that.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(paymentId, transactionId, paidAmount, successful, message);
    }
}
