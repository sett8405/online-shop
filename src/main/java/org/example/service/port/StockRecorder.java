package org.example.service.port;

import org.example.model.Quantity;

/**
 * Records the stock decrease caused by a paid order; all that the order service needs from
 * inventory management (ISP).
 */
public interface StockRecorder {

    /**
     * Decreases the stock of a product because of a sale and records it as a SALE change.
     *
     * @throws IllegalArgumentException if the product is unknown or the stock is not enough
     */
    void recordSale(String productId, Quantity quantity, String customerId);
}
