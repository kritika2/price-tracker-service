package com.pricetracker.exception;

import java.util.UUID;

/**
 * Exception thrown when a product is not found.
 */
public class ProductNotFoundException extends RuntimeException {

    private final UUID productId;

    public ProductNotFoundException(UUID productId) {
        super("Product not found with ID: " + productId);
        this.productId = productId;
    }

    public UUID getProductId() {
        return productId;
    }
}
