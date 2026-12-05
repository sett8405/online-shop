package org.example.service;

import org.example.model.PaymentAttempt;
import org.example.model.PaymentResult;
import org.example.model.PaymentStatus;
import org.example.service.port.PaymentAttemptRepository;
import org.example.service.port.PaymentGateway;

/**
 * Checks that a successful gateway result is genuine before an order is marked as paid.
 * The security rules of verification change for different reasons than the payment flow,
 * so they live in their own class (SRP).
 */
public class PaymentResultVerifier {

    private final PaymentGateway gateway;
    private final PaymentAttemptRepository attempts;

    public PaymentResultVerifier(PaymentGateway gateway, PaymentAttemptRepository attempts) {
        this.gateway = gateway;
        this.attempts = attempts;
    }

    /**
     * Checks that the result belongs to the expected attempt, the gateway issued it, its
     * transaction was not used by a confirmed payment before and its amount is correct.
     *
     * @throws IllegalStateException if any check fails
     */
    public void verify(String expectedPaymentId, PaymentResult result) {
        PaymentAttempt attempt = attempts.findById(expectedPaymentId).orElse(null);
        if (attempt == null || !result.paymentId().equals(expectedPaymentId)) {
            throw new IllegalStateException("The result belongs to another payment.");
        }
        if (!gateway.verify(result)) {
            throw new IllegalStateException("The gateway did not issue this result.");
        }
        if (result.transactionId().isEmpty()) {
            throw new IllegalStateException("The result has no transaction id.");
        }
        if (isTransactionRegistered(result.transactionId().get())) {
            throw new IllegalStateException("This transaction is already registered.");
        }
        if (!result.paidAmount().equals(attempt.amount())) {
            throw new IllegalStateException("The paid amount does not match the order total.");
        }
    }

    private boolean isTransactionRegistered(String transactionId) {
        for (PaymentAttempt attempt : attempts.findAll()) {
            if (attempt.status() == PaymentStatus.CONFIRMED && attempt.result()
                    .flatMap(PaymentResult::transactionId)
                    .filter(transactionId::equals)
                    .isPresent()) {
                return true;
            }
        }
        return false;
    }
}
