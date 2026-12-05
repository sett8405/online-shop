package org.example.service.port;

import org.example.model.Money;
import org.example.model.PaymentResult;

/**
 * The external payment gateway.
 *
 * <p>Contract for every implementation: {@link #process} always returns a result whose
 * {@code paymentId} equals the given payment id (a declined payment is a result with
 * {@code successful() == false}, not an exception). {@link #verify} returns true only for a
 * result that this gateway issued unchanged.
 */
public interface PaymentGateway {

    /**
     * Sends a payment request and returns the result announced by the gateway.
     */
    PaymentResult process(String paymentId, Money amount);

    /**
     * Returns true if {@code result} is exactly a result that this gateway issued.
     */
    boolean verify(PaymentResult result);
}
