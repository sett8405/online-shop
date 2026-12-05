package org.example.service.port;

import java.util.List;
import java.util.Optional;
import org.example.model.PaymentAttempt;

/**
 * Stores payment attempts. The saved instances themselves are kept; lists keep the order of
 * saving.
 */
public interface PaymentAttemptRepository {

    void save(PaymentAttempt attempt);

    Optional<PaymentAttempt> findById(String id);

    /**
     * Returns the attempts of one order (possibly empty).
     */
    List<PaymentAttempt> findByOrderId(String orderId);

    List<PaymentAttempt> findAll();

    int count();
}
