package org.example.service.port;

import java.util.List;
import java.util.Optional;
import org.example.model.Order;

/**
 * Stores orders. The saved instances themselves are kept; {@link #findAll()} keeps the order
 * of saving.
 */
public interface OrderRepository {

    void save(Order order);

    Optional<Order> findById(String id);

    List<Order> findAll();

    int count();
}
