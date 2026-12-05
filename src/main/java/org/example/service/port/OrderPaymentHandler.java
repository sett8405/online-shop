package org.example.service.port;

import org.example.model.Money;
import org.example.model.Order;

/**
 * The order operations that the payment service needs (ISP).
 */
public interface OrderPaymentHandler {

    /**
     * Returns a copy of one of the logged-in customer's orders.
     *
     * @throws IllegalArgumentException if the order does not belong to the customer
     */
    Order getOrderDetails(String orderId);

    /**
     * Marks an order as paid and decreases the stock of its products exactly once.
     * Nothing changes if a product is no longer available.
     *
     * @throws IllegalStateException if the order is not payable or the stock is not enough
     */
    void completePayment(String orderId, String paymentId, Money amount);
}
