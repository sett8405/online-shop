package org.example.service;

import java.util.ArrayList;
import java.util.List;
import org.example.model.Category;
import org.example.model.Product;
import org.example.service.catalog.ProductFilter;
import org.example.service.catalog.ProductSortStrategy;
import org.example.service.port.CategoryRepository;
import org.example.service.port.ProductRepository;

/**
 * Lets everybody browse the active products: list, details, search, filter, sort and
 * products of a category. Every product returned is an independent copy.
 */
public class CatalogService {

    private static final int MAX_SEARCH_LENGTH = 100;

    private final ProductRepository products;
    private final CategoryRepository categories;

    public CatalogService(ProductRepository products, CategoryRepository categories) {
        this.products = products;
        this.categories = categories;
    }

    public List<Product> getActiveProducts() {
        List<Product> result = new ArrayList<>();
        for (Product product : products.findAll()) {
            if (product.active()) {
                result.add(DefensiveCopies.copyOf(product));
            }
        }
        return result;
    }

    /**
     * Returns the details of an active product.
     *
     * @throws IllegalArgumentException if the product does not exist or is inactive
     */
    public Product getProductDetails(String id) {
        Product product = products.getById(id);
        if (!product.active()) {
            throw new IllegalArgumentException("Product is not available: " + id);
        }
        return DefensiveCopies.copyOf(product);
    }

    /**
     * Returns the active products whose name, description, brand or category name contains
     * {@code keyword} (ignoring case). The result may be empty.
     *
     * @throws IllegalArgumentException if the keyword is empty or longer than 100 characters
     */
    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Search text must not be empty.");
        }
        String text = keyword.trim().toLowerCase();
        if (text.length() > MAX_SEARCH_LENGTH) {
            throw new IllegalArgumentException(
                    "Search text must be at most " + MAX_SEARCH_LENGTH + " characters.");
        }
        List<Product> result = new ArrayList<>();
        for (Product product : getActiveProducts()) {
            if (searchableText(product).contains(text)) {
                result.add(product);
            }
        }
        return result;
    }

    /**
     * Returns the active products that match every given filter. No filter means all active
     * products.
     */
    public List<Product> filterProducts(List<ProductFilter> filters) {
        if (filters == null) {
            throw new IllegalArgumentException("Filters are required.");
        }
        List<Product> result = new ArrayList<>();
        for (Product product : getActiveProducts()) {
            if (filters.stream().allMatch(filter -> filter.matches(product))) {
                result.add(product);
            }
        }
        return result;
    }

    /**
     * Returns the active products in the order of {@code strategy}.
     */
    public List<Product> sortProducts(ProductSortStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Sort option is required.");
        }
        List<Product> result = getActiveProducts();
        result.sort(strategy.comparator());
        return result;
    }

    /**
     * Returns the active products of an active category. The result may be empty.
     *
     * @throws IllegalArgumentException if the category does not exist or is inactive
     */
    public List<Product> getProductsByCategory(String id) {
        Category category = categories.getById(id);
        if (!category.isActive()) {
            throw new IllegalArgumentException("Category is not available: " + id);
        }
        List<Product> result = new ArrayList<>();
        for (Product product : getActiveProducts()) {
            if (product.categoryId().equals(id)) {
                result.add(product);
            }
        }
        return result;
    }

    private String searchableText(Product product) {
        String categoryName = categories.getById(product.categoryId()).name();
        return String.join(" ", product.name(), product.description(), product.brand(),
                categoryName).toLowerCase();
    }
}
