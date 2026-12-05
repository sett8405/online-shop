package org.example.service;

import java.util.List;
import java.util.Map;
import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.PaymentAttempt;
import org.example.model.PaymentStatus;
import org.example.model.Product;
import org.example.model.Rating;
import org.example.model.Review;
import org.example.model.StockChange;

/**
 * Builds independent copies of stored objects, using only their public methods, so that the
 * user interface can never change stored data. Several services need the same copies, so the
 * copying lives in one place instead of being repeated in each service.
 */
final class DefensiveCopies {

    private DefensiveCopies() {
    }

    /**
     * Copies a product. The stock history is replayed from the first recorded stock value.
     */
    static Product copyOf(Product product) {
        List<StockChange> history = product.stockHistory();
        int initialStock = history.isEmpty() ? product.stock() : history.get(0).before();
        Product copy = new Product(product.id(), product.name(), product.description(),
                product.price(), initialStock, product.brand(), product.images(),
                product.categoryId(), product.active(), product.createdAt());
        for (StockChange change : history) {
            copy.changeStock(change);
        }
        for (Map.Entry<String, Rating> entry : product.ratings().entrySet()) {
            copy.rate(entry.getKey(), entry.getValue());
        }
        for (Review review : product.reviews()) {
            copy.addReview(review);
        }
        return copy;
    }

    static Order copyOf(Order order) {
        Order copy = new Order(order.id(), order.customerId(), order.items(), order.createdAt());
        order.shippingAddress().ifPresent(copy::assignAddress);
        if (order.status() == OrderStatus.PAID) {
            copy.markPaid(order.confirmedPaymentId().get(), order.total(), order.paidAt().get());
        }
        return copy;
    }

    static PaymentAttempt copyOf(PaymentAttempt attempt) {
        PaymentAttempt copy = new PaymentAttempt(attempt.id(), attempt.orderId(),
                attempt.amount(), attempt.createdAt());
        if (attempt.result().isPresent()) {
            boolean verified = attempt.status() == PaymentStatus.CONFIRMED;
            copy.recordResult(attempt.result().get(), verified, attempt.completedAt().get());
        }
        return copy;
    }

    static Cart copyOf(Cart cart) {
        Cart copy = new Cart(cart.id(), cart.ownerId());
        for (CartItem item : cart.items().values()) {
            copy.add(item.productId(), item.quantity());
        }
        return copy;
    }
}
