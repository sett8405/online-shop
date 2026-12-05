package org.example.infrastructure;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import org.example.model.Money;
import org.example.model.PaymentResult;
import org.example.service.port.PaymentGateway;

/**
 * An in-memory payment gateway used instead of a real bank connection.
 * Each payment fails at random with probability {@link #FAILURE_PROBABILITY}.
 */
public class SimulatedPaymentGateway implements PaymentGateway {

    private static final double FAILURE_PROBABILITY = 0.3;

    private final Map<String, PaymentResult> issuedResults;
    private final Random random;

    public SimulatedPaymentGateway() {
        this.issuedResults = new HashMap<>();
        this.random = new Random();
    }

    @Override
    public PaymentResult process(String paymentId, Money amount) {
        PaymentResult result;
        if (random.nextDouble() < FAILURE_PROBABILITY) {
            result = new PaymentResult(paymentId, Optional.empty(), amount, false,
                    "The bank declined the payment (simulated).");
        } else {
            String transactionId = "TX-" + UUID.randomUUID();
            result = new PaymentResult(paymentId, Optional.of(transactionId), amount, true,
                    "Payment completed (simulated).");
        }
        issuedResults.put(paymentId, result);
        return result;
    }

    @Override
    public boolean verify(PaymentResult result) {
        if (result == null) {
            return false;
        }
        PaymentResult issued = issuedResults.get(result.paymentId());
        return result.equals(issued);
    }
}
