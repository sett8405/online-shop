package org.example.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.example.model.Product;
import org.example.model.Rating;
import org.example.model.Review;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.ProductRepository;
import org.example.service.port.PurchaseHistory;

/**
 * Lets customers who bought a product review and rate it, and shows the reviews publicly.
 */
public class ReviewService {

    private final ProductRepository products;
    private final PurchaseHistory purchases;
    private final CurrentUserProvider currentUser;

    public ReviewService(ProductRepository products, PurchaseHistory purchases,
                         CurrentUserProvider currentUser) {
        this.products = products;
        this.purchases = purchases;
        this.currentUser = currentUser;
    }

    /**
     * Saves a text review of a product bought by the logged-in customer.
     *
     * @throws IllegalArgumentException if the product does not exist or the text is invalid
     * @throws IllegalStateException    if the customer has not bought the product
     */
    public PublicReviewView submitReview(String productId, String text) {
        String customerId = currentUser.requireCustomerId();
        Product product = products.getById(productId);
        requirePurchase(customerId, productId);
        String id = productId + "-R" + (product.reviews().size() + 1);
        Review review = new Review(id, customerId, text, LocalDateTime.now());
        product.addReview(review);
        return toView(review);
    }

    /**
     * Saves the rating (1 to 5) of a product bought by the logged-in customer. A new rating
     * replaces the customer's previous rating of the product.
     */
    public void rateProduct(String productId, int score) {
        String customerId = currentUser.requireCustomerId();
        Product product = products.getById(productId);
        Rating rating = new Rating(score);
        requirePurchase(customerId, productId);
        product.rate(customerId, rating);
    }

    /**
     * Returns the reviews of a product without personal information about their authors.
     */
    public List<PublicReviewView> getReviews(String productId) {
        List<PublicReviewView> result = new ArrayList<>();
        for (Review review : products.getById(productId).reviews()) {
            result.add(toView(review));
        }
        return result;
    }

    private void requirePurchase(String customerId, String productId) {
        if (!purchases.hasPurchased(customerId, productId)) {
            throw new IllegalStateException("Only customers who bought this product can do this.");
        }
    }

    private static PublicReviewView toView(Review review) {
        String publicAuthor = "Verified buyer #" + review.authorId();
        return new PublicReviewView(review.id(), publicAuthor, review.text(), review.createdAt());
    }
}
