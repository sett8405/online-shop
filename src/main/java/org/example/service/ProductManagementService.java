package org.example.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.example.model.Money;
import org.example.model.Product;
import org.example.model.StockChange;
import org.example.model.StockChangeType;
import org.example.service.port.CategoryRepository;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.ProductRepository;

/**
 * Lets the admin create, edit and deactivate products.
 */
public class ProductManagementService {

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final CurrentUserProvider currentUser;

    public ProductManagementService(ProductRepository products, CategoryRepository categories,
                                    CurrentUserProvider currentUser) {
        this.products = products;
        this.categories = categories;
        this.currentUser = currentUser;
    }

    /**
     * Creates a new active product and returns a copy of it. Admin only.
     *
     * @throws IllegalArgumentException if a value is invalid or the category does not exist
     */
    public Product createProduct(String name, String description, Money price, int stock,
                                 String brand, List<String> images, String categoryId) {
        currentUser.requireAdminId();
        categories.getById(categoryId);
        String id = "P-" + (products.count() + 1);
        Product product = new Product(id, name, description, price, stock, brand, images,
                categoryId, true, LocalDateTime.now());
        products.save(product);
        return DefensiveCopies.copyOf(product);
    }

    /**
     * Edits the information and the stock of a product. A stock change is recorded in the
     * stock history. Nothing changes if a value is invalid. Admin only.
     */
    public void editProduct(String id, String name, String description, Money price, int stock,
                            String brand, List<String> images, String categoryId) {
        String adminId = currentUser.requireAdminId();
        Product product = products.getById(id);
        categories.getById(categoryId);
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        Optional<StockChange> stockChange = Optional.empty();
        if (stock != product.stock()) {
            StockChangeType type = stock > product.stock()
                    ? StockChangeType.INCREASE
                    : StockChangeType.DECREASE;
            int amount = Math.abs(stock - product.stock());
            stockChange = Optional.of(StockChangeFactory.create(product, type, amount, adminId));
        }
        product.updateDetails(name, description, price, brand, images, categoryId);
        stockChange.ifPresent(product::changeStock);
    }

    /**
     * Makes a product inactive. Earlier orders keep their own copy of the product data.
     * Admin only.
     */
    public void deactivateProduct(String id) {
        currentUser.requireAdminId();
        products.getById(id).deactivate();
    }
}
