package org.example.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.PaymentAttempt;
import org.example.model.PaymentResult;
import org.example.model.PaymentStatus;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.PaymentAttemptRepository;
import org.example.service.port.PaymentGateway;

/**
 * Pays orders through the payment gateway and records every payment attempt. A successful
 * payment is confirmed only once, after {@link PaymentResultVerifier} accepts the result.
 */
public class PaymentService {

    private final PaymentAttemptRepository attempts;
    private final OrderService orders;
    private final PaymentGateway gateway;
    private final CurrentUserProvider currentUser;

    public PaymentService(PaymentAttemptRepository attempts, OrderService orders,
                          PaymentGateway gateway,
                          CurrentUserProvider currentUser) {
        this.attempts = attempts;
        this.orders = orders;
        this.gateway = gateway;
        this.currentUser = currentUser;
    }

    /**
     * Makes the first payment attempt for one of the logged-in customer's orders.
     *
     * @return a copy of the recorded attempt (CONFIRMED or FAILED)
     * @throws IllegalStateException if the order is paid, has no address yet, or was already
     *                               attempted (use {@link #retryPayment(String)} then), or if a
     *                               successful result could not be confirmed
     */
    public PaymentAttempt payOrder(String orderId) {
        Order order = getPayableOrder(orderId);
        if (!attempts.findByOrderId(orderId).isEmpty()) {
            throw new IllegalStateException(
                    "This order already has a payment attempt; use retry payment.");
        }
        return makeAttempt(order);
    }

    /**
     * Makes a new payment attempt after a failed or not confirmed attempt.
     *
     * @return a copy of the recorded attempt
     * @throws IllegalStateException if the order is paid, has no address, or has no earlier
     *                               attempt
     */
    public PaymentAttempt retryPayment(String orderId) {
        Order order = getPayableOrder(orderId);
        if (attempts.findByOrderId(orderId).isEmpty()) {
            throw new IllegalStateException("There is no earlier payment to retry; pay first.");
        }
        return makeAttempt(order);
    }

    /**
     * Returns copies of the payment attempts of one of the logged-in customer's orders.
     */
    public List<PaymentAttempt> getPaymentsOfOrder(String orderId) {
        orders.getOrderDetails(orderId);
        List<PaymentAttempt> result = new ArrayList<>();
        for (PaymentAttempt attempt : attempts.findByOrderId(orderId)) {
            result.add(DefensiveCopies.copyOf(attempt));
        }
        return result;
    }

    private Order getPayableOrder(String orderId) {
        currentUser.requireCustomerId();
        Order order = orders.getOrderDetails(orderId);
        if (order.status() == OrderStatus.PAID) {
            throw new IllegalStateException("This order is already paid.");
        }
        if (!order.isPayable()) {
            throw new IllegalStateException("Please choose a shipping address first.");
        }
        return order;
    }

    /**
     * Checks that a successful gateway result is genuine: it belongs to the expected attempt,
     * the gateway issued it, its transaction was not used before and its amount is correct.
     *
     * @throws IllegalStateException if any check fails
     */
    private void verifyResult(String expectedPaymentId, PaymentResult result) {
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

    /**
     * Returns true if a confirmed attempt already uses {@code transactionId}.
     */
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

    private PaymentAttempt makeAttempt(Order order) {
        String paymentId = "PAY-" + (attempts.count() + 1);
        PaymentAttempt attempt =
                new PaymentAttempt(paymentId, order.id(), order.total(), LocalDateTime.now());
        attempts.save(attempt);

        PaymentResult result = gateway.process(paymentId, attempt.amount());
        if (!result.successful()) {
            attempt.recordResult(result, false, LocalDateTime.now());
            return DefensiveCopies.copyOf(attempt);
        }
        try {
            verifyResult(paymentId, result);
            orders.completePayment(order.id(), paymentId, result.paidAmount());
        } catch (IllegalStateException | IllegalArgumentException e) {
            attempt.recordResult(result, false, LocalDateTime.now());
            throw new IllegalStateException("Payment was not confirmed: " + e.getMessage(), e);
        }
        attempt.recordResult(result, true, LocalDateTime.now());
        return DefensiveCopies.copyOf(attempt);
    }
}
