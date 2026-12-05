package org.example.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * An order of a customer. Its items and total never change after creation.
 *
 * <p>Rep invariant: {@code items} is not empty; {@code total} equals the sum of the item
 * subtotals; {@code status == PAID} exactly when {@code paidAt} and {@code confirmedPaymentId}
 * are present; {@code status != DRAFT} exactly when {@code shippingAddress} is present.
 */
public final class Order {

    private final String id;
    private final String customerId;
    private final List<OrderItem> items;
    private final Money total;
    private Optional<AddressDetails> shippingAddress;
    private OrderStatus status;
    private final LocalDateTime createdAt;
    private Optional<LocalDateTime> paidAt;
    private Optional<String> confirmedPaymentId;

    /**
     * Creates a DRAFT order. The total is calculated from {@code items}.
     *
     * @throws IllegalArgumentException if {@code items} is empty
     */
    public Order(String id, String customerId, List<OrderItem> items, LocalDateTime createdAt) {
        if (id == null || customerId == null || createdAt == null) {
            throw new IllegalArgumentException("Order id, customer id and time are required.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("An order needs at least one item.");
        }
        this.id = id;
        this.customerId = customerId;
        this.items = new ArrayList<>(items);
        this.total = sumOf(this.items);
        this.shippingAddress = Optional.empty();
        this.status = OrderStatus.DRAFT;
        this.createdAt = createdAt;
        this.paidAt = Optional.empty();
        this.confirmedPaymentId = Optional.empty();
    }

    /**
     * Sets the shipping address and makes the order ready for payment.
     *
     * @throws IllegalStateException if the order is already paid
     */
    public void assignAddress(AddressDetails address) {
        if (address == null) {
            throw new IllegalArgumentException("Shipping address is required.");
        }
        if (status == OrderStatus.PAID) {
            throw new IllegalStateException("The address of a paid order cannot change.");
        }
        shippingAddress = Optional.of(address);
        status = OrderStatus.AWAITING_PAYMENT;
    }

    /**
     * Marks the order as paid by the payment with {@code paymentId}.
     *
     * @throws IllegalStateException    if the order is not payable
     * @throws IllegalArgumentException if {@code verifiedAmount} differs from the total
     */
    public void markPaid(String paymentId, Money verifiedAmount, LocalDateTime now) {
        if (!isPayable()) {
            throw new IllegalStateException("Order " + id + " is not ready for payment.");
        }
        if (paymentId == null || verifiedAmount == null || now == null) {
            throw new IllegalArgumentException("Payment id, amount and time are required.");
        }
        if (!verifiedAmount.equals(total)) {
            throw new IllegalArgumentException("Paid amount does not match the order total.");
        }
        status = OrderStatus.PAID;
        paidAt = Optional.of(now);
        confirmedPaymentId = Optional.of(paymentId);
    }

    /**
     * Returns true if the order has a shipping address and is not paid yet.
     */
    public boolean isPayable() {
        return status == OrderStatus.AWAITING_PAYMENT;
    }

    public boolean containsProduct(String productId) {
        for (OrderItem item : items) {
            if (item.productId().equals(productId)) {
                return true;
            }
        }
        return false;
    }

    public String id() {
        return id;
    }

    public String customerId() {
        return customerId;
    }

    public List<OrderItem> items() {
        return new ArrayList<>(items);
    }

    public Money total() {
        return total;
    }

    public Optional<AddressDetails> shippingAddress() {
        return shippingAddress;
    }

    public OrderStatus status() {
        return status;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }

    public Optional<LocalDateTime> paidAt() {
        return paidAt;
    }

    public Optional<String> confirmedPaymentId() {
        return confirmedPaymentId;
    }

    private static Money sumOf(List<OrderItem> orderItems) {
        Money sum = new Money(BigDecimal.ZERO);
        for (OrderItem item : orderItems) {
            sum = sum.add(item.subtotal());
        }
        return sum;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Order)) {
            return false;
        }
        return id.equals(((Order) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
