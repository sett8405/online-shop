package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

/**
 * A product of the shop, together with its ratings, reviews and stock history.
 *
 * <p>Rep invariant: {@code name} and {@code categoryId} are not blank; {@code price} is not null;
 * {@code stock >= 0}; if {@code stockHistory} is not empty, its last change has
 * {@code after() == stock}; every key of {@code ratings} is a customer id
 * (so each customer has at most one current rating).
 */
public final class Product {

    private final String id;
    private String name;
    private String description;
    private Money price;
    private int stock;
    private String brand;
    private final List<String> images;
    private String categoryId;
    private boolean active;
    private final LocalDateTime createdAt;
    private final Map<String, Rating> ratings;
    private final List<Review> reviews;
    private final List<StockChange> stockHistory;

    /**
     * Creates a product.
     *
     * @throws IllegalArgumentException if a required value is missing or {@code stock} is negative
     */
    public Product(String id, String name, String description, Money price, int stock,
                   String brand, List<String> images, String categoryId, boolean active,
                   LocalDateTime createdAt) {
        if (id == null || id.isBlank() || createdAt == null) {
            throw new IllegalArgumentException("Product id and creation time are required.");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        this.id = id;
        this.images = new ArrayList<>();
        setDetails(name, description, price, brand, images, categoryId);
        this.stock = stock;
        this.active = active;
        this.createdAt = createdAt;
        this.ratings = new LinkedHashMap<>();
        this.reviews = new ArrayList<>();
        this.stockHistory = new ArrayList<>();
    }

    /**
     * Replaces the editable information of this product. Nothing changes if a value is invalid.
     *
     * @throws IllegalArgumentException if {@code name} or {@code categoryId} is blank,
     *                                  or {@code price} is null
     */
    public void updateDetails(String name, String description, Money price, String brand,
                              List<String> images, String categoryId) {
        setDetails(name, description, price, brand, images, categoryId);
    }

    private void setDetails(String name, String description, Money price, String brand,
                            List<String> images, String categoryId) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name is required.");
        }
        if (price == null) {
            throw new IllegalArgumentException("Product price is required.");
        }
        if (categoryId == null || categoryId.isBlank()) {
            throw new IllegalArgumentException("Product category is required.");
        }
        this.name = name.trim();
        this.description = description == null ? "" : description.trim();
        this.price = price;
        this.brand = brand == null ? "" : brand.trim();
        this.images.clear();
        if (images != null) {
            this.images.addAll(images);
        }
        this.categoryId = categoryId;
    }

    /**
     * Applies {@code change} to the stock and adds it to the stock history.
     *
     * @throws IllegalArgumentException if the change belongs to another product or does not
     *                                  start from the current stock
     */
    public void changeStock(StockChange change) {
        if (change == null || !change.productId().equals(id)) {
            throw new IllegalArgumentException("Stock change does not belong to this product.");
        }
        if (change.before() != stock) {
            throw new IllegalArgumentException("Stock change does not match the current stock.");
        }
        stock = change.after();
        stockHistory.add(change);
    }

    /**
     * Makes the product inactive. Inactive products are not listed and cannot be bought.
     *
     * @throws IllegalStateException if the product is already inactive
     */
    public void deactivate() {
        if (!active) {
            throw new IllegalStateException("Product is already inactive.");
        }
        active = false;
    }

    /**
     * Returns true if the product is active and at least {@code quantity} items are in stock.
     */
    public boolean canFulfill(Quantity quantity) {
        return active && stock >= quantity.value();
    }

    public void addReview(Review review) {
        if (review == null) {
            throw new IllegalArgumentException("Review is required.");
        }
        reviews.add(review);
    }

    /**
     * Saves the rating of a customer. A new rating replaces the customer's previous one.
     */
    public void rate(String customerId, Rating rating) {
        if (customerId == null || rating == null) {
            throw new IllegalArgumentException("Customer id and rating are required.");
        }
        ratings.put(customerId, rating);
    }

    /**
     * Returns the average score, or an empty value if nobody has rated the product.
     */
    public OptionalDouble averageRating() {
        return ratings.values().stream().mapToInt(Rating::score).average();
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public Money price() {
        return price;
    }

    public int stock() {
        return stock;
    }

    public String brand() {
        return brand;
    }

    public List<String> images() {
        return new ArrayList<>(images);
    }

    public String categoryId() {
        return categoryId;
    }

    public boolean active() {
        return active;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }

    public Map<String, Rating> ratings() {
        return new LinkedHashMap<>(ratings);
    }

    public List<Review> reviews() {
        return new ArrayList<>(reviews);
    }

    public List<StockChange> stockHistory() {
        return new ArrayList<>(stockHistory);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Product)) {
            return false;
        }
        return id.equals(((Product) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
