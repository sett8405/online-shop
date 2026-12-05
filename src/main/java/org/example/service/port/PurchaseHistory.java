package org.example.service.port;

/**
 * Answers whether a customer bought a product; all that the review service needs from the
 * order service (ISP).
 */
public interface PurchaseHistory {

    /**
     * Returns true if the customer has a paid order that contains the product.
     */
    boolean hasPurchased(String customerId, String productId);
}
