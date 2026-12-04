package org.example.service;

import org.example.model.Money;
import org.example.model.PaymentResult;

/**
 * The external payment gateway.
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
