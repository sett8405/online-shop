package org.example.service;

import java.util.ArrayList;
import java.util.List;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.OrderRepository;

/**
 * Lets the admin see all orders and filter them by status. Kept apart from the customer's
 * order service because the admin is a different actor with different reasons to change.
 */
public class OrderManagementService {

    private final OrderRepository orders;
    private final CurrentUserProvider currentUser;

    public OrderManagementService(OrderRepository orders, CurrentUserProvider currentUser) {
        this.orders = orders;
        this.currentUser = currentUser;
    }

    /**
     * Returns copies of all orders. Admin only.
     */
    public List<Order> getAllOrders() {
        currentUser.requireAdminId();
        List<Order> result = new ArrayList<>();
        for (Order order : orders.findAll()) {
            result.add(DefensiveCopies.copyOf(order));
        }
        return result;
    }

    /**
     * Returns copies of the orders with {@code status}. Admin only.
     */
    public List<Order> filterOrdersByStatus(OrderStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Order status is required.");
        }
        List<Order> result = new ArrayList<>();
        for (Order order : getAllOrders()) {
            if (order.status() == status) {
                result.add(order);
            }
        }
        return result;
    }
}
