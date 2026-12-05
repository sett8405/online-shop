package org.example.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.example.model.Category;
import org.example.model.Money;
import org.example.model.Product;
import org.example.model.ProductSortOption;
import org.example.model.Quantity;
import org.example.model.Rating;
import org.example.model.Review;
import org.example.model.StockChange;
import org.example.model.StockChangeType;
import org.example.service.port.CurrentUserProvider;

/**
 * Manages the product catalog: browsing, search, filter, sort, inventory and product
 * management by the admin. Products are stored in memory. Every product returned to the
 * caller is an independent copy.
 */
public class ProductService {

    private static final int MAX_SEARCH_LENGTH = 100;

    private final Map<String, Product> products;
    private final CurrentUserProvider currentUser;
    private final CategoryService categories;

    public ProductService(CurrentUserProvider currentUser, CategoryService categories) {
        this.products = new LinkedHashMap<>();
        this.currentUser = currentUser;
        this.categories = categories;
    }

    public List<Product> getActiveProducts() {
        List<Product> result = new ArrayList<>();
        for (Product product : products.values()) {
            if (product.active()) {
                result.add(copyOf(product));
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
        Product product = findProduct(id);
        if (!product.active()) {
            throw new IllegalArgumentException("Product is not available: " + id);
        }
        return copyOf(product);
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
     * Returns the active products that match every given filter. Empty filters are ignored.
     * A product with no rating does not match a minimum rating.
     *
     * @throws IllegalArgumentException if the category does not exist or minPrice > maxPrice
     */
    public List<Product> filterProducts(Optional<String> categoryId, Optional<Money> minPrice,
                                        Optional<Money> maxPrice, Optional<String> brand,
                                        Optional<Rating> minRating, boolean onlyInStock) {
        categoryId.ifPresent(categories::getCategory);
        if (minPrice.isPresent() && maxPrice.isPresent()
                && minPrice.get().compareTo(maxPrice.get()) > 0) {
            throw new IllegalArgumentException("Minimum price cannot be more than maximum price.");
        }
        List<Product> result = new ArrayList<>();
        for (Product product : getActiveProducts()) {
            boolean matches = categoryId.map(id -> id.equals(product.categoryId())).orElse(true)
                    && minPrice.map(min -> product.price().compareTo(min) >= 0).orElse(true)
                    && maxPrice.map(max -> product.price().compareTo(max) <= 0).orElse(true)
                    && brand.map(name -> name.trim().equalsIgnoreCase(product.brand()))
                            .orElse(true)
                    && minRating.map(min -> product.averageRating().orElse(0) >= min.score())
                            .orElse(true)
                    && (!onlyInStock || product.stock() > 0);
            if (matches) {
                result.add(product);
            }
        }
        return result;
    }

    /**
     * Returns the active products sorted by {@code option}.
     * Popularity is the number of customers who rated the product.
     */
    public List<Product> sortProducts(ProductSortOption option) {
        if (option == null) {
            throw new IllegalArgumentException("Sort option is required.");
        }
        List<Product> result = getActiveProducts();
        result.sort(comparatorFor(option));
        return result;
    }

    /**
     * Returns the active products of an active category. The result may be empty.
     *
     * @throws IllegalArgumentException if the category does not exist or is inactive
     */
    public List<Product> getProductsByCategory(String id) {
        Category category = categories.getCategory(id);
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

    /**
     * Returns all products (active and inactive) with their current stock. Admin only.
     */
    public List<Product> getInventory() {
        currentUser.requireAdminId();
        List<Product> result = new ArrayList<>();
        for (Product product : products.values()) {
            result.add(copyOf(product));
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
        Product product = findProduct(productId);
        if (delta == 0) {
            throw new IllegalArgumentException("The change must not be zero.");
        }
        StockChangeType type = delta > 0 ? StockChangeType.INCREASE : StockChangeType.DECREASE;
        StockChange change = createStockChange(product, type, Math.abs(delta), adminId);
        product.changeStock(change);
        return change;
    }

    /**
     * Creates a new active product and returns a copy of it. Admin only.
     *
     * @throws IllegalArgumentException if a value is invalid or the category does not exist
     */
    public Product createProduct(String name, String description, Money price, int stock,
                                 String brand, List<String> images, String categoryId) {
        currentUser.requireAdminId();
        categories.getCategory(categoryId);
        String id = "P-" + (products.size() + 1);
        Product product = new Product(id, name, description, price, stock, brand, images,
                categoryId, true, LocalDateTime.now());
        products.put(id, product);
        return copyOf(product);
    }

    /**
     * Edits the information and the stock of a product. A stock change is recorded in the
     * stock history. Nothing changes if a value is invalid. Admin only.
     */
    public void editProduct(String id, String name, String description, Money price, int stock,
                            String brand, List<String> images, String categoryId) {
        String adminId = currentUser.requireAdminId();
        Product product = findProduct(id);
        categories.getCategory(categoryId);
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        Optional<StockChange> stockChange = Optional.empty();
        if (stock != product.stock()) {
            StockChangeType type = stock > product.stock()
                    ? StockChangeType.INCREASE
                    : StockChangeType.DECREASE;
            int amount = Math.abs(stock - product.stock());
            stockChange = Optional.of(createStockChange(product, type, amount, adminId));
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
        findProduct(id).deactivate();
    }

    /**
     * Returns the stored product (not a copy) so that other services in this package can
     * change it through its own methods.
     *
     * @throws IllegalArgumentException if there is no such product
     */
    Product findProduct(String id) {
        Product product = products.get(id);
        if (product == null) {
            throw new IllegalArgumentException("Product not found: " + id);
        }
        return product;
    }

    /**
     * Decreases the stock because of a paid order and records it as a SALE.
     */
    void recordSale(String productId, Quantity quantity, String customerId) {
        Product product = findProduct(productId);
        product.changeStock(
                createStockChange(product, StockChangeType.SALE, quantity.value(), customerId));
    }

    private StockChange createStockChange(Product product, StockChangeType type, int amount,
                                          String actorId) {
        int before = product.stock();
        int after;
        try {
            after = type == StockChangeType.INCREASE
                    ? Math.addExact(before, amount)
                    : Math.subtractExact(before, amount);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Stock is too large.", e);
        }
        if (after < 0) {
            throw new IllegalArgumentException(
                    "Not enough stock: only " + before + " left for " + product.name() + ".");
        }
        String id = product.id() + "-S" + (product.stockHistory().size() + 1);
        return new StockChange(id, product.id(), type, amount, before, after, actorId,
                LocalDateTime.now());
    }

    private String searchableText(Product product) {
        String categoryName = categories.getCategory(product.categoryId()).name();
        return String.join(" ", product.name(), product.description(), product.brand(),
                categoryName).toLowerCase();
    }

    private static Comparator<Product> comparatorFor(ProductSortOption option) {
        switch (option) {
            case CHEAPEST:
                return Comparator.comparing(Product::price, Money::compareTo);
            case MOST_EXPENSIVE:
                return Comparator.comparing(Product::price, Money::compareTo).reversed();
            case NEWEST:
                return Comparator.comparing(Product::createdAt).reversed();
            case MOST_POPULAR:
                return Comparator.comparingInt((Product p) -> p.ratings().size()).reversed();
            case HIGHEST_RATED:
                return Comparator.comparingDouble((Product p) -> p.averageRating().orElse(0))
                        .reversed();
            default:
                throw new IllegalArgumentException("Unknown sort option: " + option);
        }
    }

    /**
     * Builds an independent copy of {@code product} using only its public methods.
     * The stock history is replayed from the first recorded stock value.
     */
    private static Product copyOf(Product product) {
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
