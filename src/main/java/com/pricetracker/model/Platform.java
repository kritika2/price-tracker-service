package com.pricetracker.model;

/**
 * Supported e-commerce platforms for scraping.
 */
public enum Platform {
    
    /**
     * Amazon marketplace.
     */
    AMAZON,
    
    /**
     * Flipkart marketplace.
     */
    FLIPKART,
    
    /**
     * Generic website (custom selectors required).
     */
    GENERIC
}
