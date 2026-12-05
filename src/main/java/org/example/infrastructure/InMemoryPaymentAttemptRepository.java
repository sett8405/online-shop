package org.example.infrastructure;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.example.model.PaymentAttempt;
import org.example.service.port.PaymentAttemptRepository;

/**
 * Keeps payment attempts in memory, in the order they were saved.
 */
public class InMemoryPaymentAttemptRepository implements PaymentAttemptRepository {

    private final Map<String, PaymentAttempt> attempts = new LinkedHashMap<>();

    @Override
    public void save(PaymentAttempt attempt) {
        attempts.put(attempt.id(), attempt);
    }

    @Override
    public Optional<PaymentAttempt> findById(String id) {
        return Optional.ofNullable(attempts.get(id));
    }

    @Override
    public List<PaymentAttempt> findByOrderId(String orderId) {
        List<PaymentAttempt> result = new ArrayList<>();
        for (PaymentAttempt attempt : attempts.values()) {
            if (attempt.orderId().equals(orderId)) {
                result.add(attempt);
            }
        }
        return result;
    }

    @Override
    public List<PaymentAttempt> findAll() {
        return new ArrayList<>(attempts.values());
    }

    @Override
    public int count() {
        return attempts.size();
    }
}
