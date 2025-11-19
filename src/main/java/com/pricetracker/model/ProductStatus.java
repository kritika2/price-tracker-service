package com.pricetracker.model;

/**
 * Status of a tracked product.
 */
public enum ProductStatus {
    
    /**
     * Product is actively being tracked.
     */
    ACTIVE,
    
    /**
     * Product tracking is paused.
     */
    PAUSED,
    
    /**
     * Product is no longer available on the source site.
     */
    UNAVAILABLE,
    
    /**
     * Scraping failed multiple times.
     */
    ERROR
}

