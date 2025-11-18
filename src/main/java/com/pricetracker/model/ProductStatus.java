package com.pricetracker.model;

/**
 * Status of a tracked product.
 */
public enum ProductStatus {
    
    /**
     * Product is being actively tracked.
     */
    ACTIVE,
    
    /**
     * Product tracking is paused.
     */
    PAUSED,
    
    /**
     * Product is no longer available on the source.
     */
    UNAVAILABLE,
    
    /**
     * Error occurred while scraping the product.
     */
    ERROR
}
