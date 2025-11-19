package com.pricetracker.model;

/**
 * Enumeration representing the tracking status of a product.
 */
public enum TrackingStatus {
    
    /**
     * Product is actively being tracked.
     */
    ACTIVE,
    
    /**
     * Tracking is paused.
     */
    PAUSED,
    
    /**
     * Product tracking failed (e.g., page not found).
     */
    FAILED,
    
    /**
     * Tracking completed (target price reached).
     */
    COMPLETED
}

