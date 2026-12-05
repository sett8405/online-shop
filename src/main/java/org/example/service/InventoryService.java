package org.example.service;

import java.util.ArrayList;
import java.util.List;
import org.example.model.Product;
import org.example.model.Quantity;
import org.example.model.StockChange;
import org.example.model.StockChangeType;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.ProductRepository;
import org.example.service.port.StockRecorder;

/**
 * Manages the stock of products: the admin's inventory view and stock changes, and the
 * stock decrease of paid orders. Every stock change is recorded in the product's history.
 */
public class InventoryService implements StockRecorder {

    private final ProductRepository products;
    private final CurrentUserProvider currentUser;

    public InventoryService(ProductRepository products, CurrentUserProvider currentUser) {
        this.products = products;
        this.currentUser = currentUser;
    }

    /**
     * Returns copies of all products (active and inactive) with their current stock and stock
     * history. Admin only.
     */
    public List<Product> getInventory() {
        currentUser.requireAdminId();
        List<Product> result = new ArrayList<>();
        for (Product product : products.findAll()) {
            result.add(DefensiveCopies.copyOf(product));
        }
        return result;
    }

    /**
     * Increases (positive {@code delta}) or decreases (negative {@code delta}) the stock of a
     * product and records the change. Admin only.
     *
     * @throws IllegalArgumentException if {@code delta} is 0, the product does not exist,
     *                                  or the stock would become negative or overflow
     */
    public StockChange changeStock(String productId, int delta) {
        String adminId = currentUser.requireAdminId();
        Product product = products.getById(productId);
        if (delta == 0) {
            throw new IllegalArgumentException("The change must not be zero.");
        }
        StockChangeType type = delta > 0 ? StockChangeType.INCREASE : StockChangeType.DECREASE;
        StockChange change = StockChangeFactory.create(product, type, Math.abs(delta), adminId);
        product.changeStock(change);
        return change;
    }

    @Override
    public void recordSale(String productId, Quantity quantity, String customerId) {
        Product product = products.getById(productId);
        product.changeStock(StockChangeFactory.create(product, StockChangeType.SALE,
                quantity.value(), customerId));
    }
}
