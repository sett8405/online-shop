package org.example.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.PaymentAttempt;
import org.example.model.PaymentResult;
import org.example.model.PaymentStatus;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.PaymentGateway;

/**
 * Pays orders through the payment gateway, checks the gateway result and records every
 * payment attempt. A successful payment is confirmed only once.
 */
public class PaymentService {

    private final Map<String, PaymentAttempt> attempts;
    private final Map<String, String> transactionOwners;
    private final CurrentUserProvider currentUser;
    private final OrderService orders;
    private final PaymentGateway gateway;

    public PaymentService(CurrentUserProvider currentUser, OrderService orders,
                          PaymentGateway gateway) {
        this.attempts = new LinkedHashMap<>();
        this.transactionOwners = new LinkedHashMap<>();
        this.currentUser = currentUser;
        this.orders = orders;
        this.gateway = gateway;
    }

    /**
     * Makes the first payment attempt for one of the logged-in customer's orders.
     *
     * @return a copy of the recorded attempt (CONFIRMED, FAILED or NOT_CONFIRMED)
     * @throws IllegalStateException if the order is paid, has no address yet, or was already
     *                               attempted (use {@link #retryPayment(String)} then)
     */
    public PaymentAttempt payOrder(String orderId) {
        Order order = getPayableOrder(orderId);
        if (!attemptsOf(orderId).isEmpty()) {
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
        if (attemptsOf(orderId).isEmpty()) {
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
        for (PaymentAttempt attempt : attemptsOf(orderId)) {
            result.add(copyOf(attempt));
        }
        return result;
    }

    /**
     * Checks that a successful gateway result is genuine: it belongs to the expected attempt,
     * the gateway issued it, its transaction was not used before and its amount is correct.
     *
     * @throws IllegalStateException if any check fails
     */
    private void verifyResult(String expectedPaymentId, PaymentResult result) {
        PaymentAttempt attempt = attempts.get(expectedPaymentId);
        if (attempt == null || !result.paymentId().equals(expectedPaymentId)) {
            throw new IllegalStateException("The result belongs to another payment.");
        }
        if (!gateway.verify(result)) {
            throw new IllegalStateException("The gateway did not issue this result.");
        }
        if (result.transactionId().isEmpty()) {
            throw new IllegalStateException("The result has no transaction id.");
        }
        if (transactionOwners.containsKey(result.transactionId().get())) {
            throw new IllegalStateException("This transaction is already registered.");
        }
        if (!result.paidAmount().equals(attempt.amount())) {
            throw new IllegalStateException("The paid amount does not match the order total.");
        }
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

    private PaymentAttempt makeAttempt(Order order) {
        String paymentId = "PAY-" + (attempts.size() + 1);
        PaymentAttempt attempt =
                new PaymentAttempt(paymentId, order.id(), order.total(), LocalDateTime.now());
        attempts.put(paymentId, attempt);

        PaymentResult result = gateway.process(paymentId, attempt.amount());
        if (!result.successful()) {
            attempt.recordResult(result, false, LocalDateTime.now());
            return copyOf(attempt);
        }
        try {
            verifyResult(paymentId, result);
            orders.completePayment(order.id(), paymentId, result.paidAmount());
        } catch (IllegalStateException | IllegalArgumentException e) {
            attempt.recordResult(result, false, LocalDateTime.now());
            throw new IllegalStateException("Payment was not confirmed: " + e.getMessage(), e);
        }
        attempt.recordResult(result, true, LocalDateTime.now());
        transactionOwners.put(result.transactionId().get(), paymentId);
        return copyOf(attempt);
    }

    private List<PaymentAttempt> attemptsOf(String orderId) {
        List<PaymentAttempt> result = new ArrayList<>();
        for (PaymentAttempt attempt : attempts.values()) {
            if (attempt.orderId().equals(orderId)) {
                result.add(attempt);
            }
        }
        return result;
    }

    private static PaymentAttempt copyOf(PaymentAttempt attempt) {
        PaymentAttempt copy = new PaymentAttempt(attempt.id(), attempt.orderId(),
                attempt.amount(), attempt.createdAt());
        if (attempt.result().isPresent()) {
            boolean verified = attempt.status() == PaymentStatus.CONFIRMED;
            copy.recordResult(attempt.result().get(), verified, attempt.completedAt().get());
        }
        return copy;
    }
}
