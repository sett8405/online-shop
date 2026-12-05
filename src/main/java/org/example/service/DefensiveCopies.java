package org.example.service;

import java.util.List;
import java.util.Map;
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
}
