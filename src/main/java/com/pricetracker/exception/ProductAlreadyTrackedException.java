package com.pricetracker.exception;

/**
 * Exception thrown when trying to track a product that is already being tracked.
 */
public class ProductAlreadyTrackedException extends RuntimeException {

    private final String url;

    public ProductAlreadyTrackedException(String url) {
        super("Product is already being tracked: " + url);
        this.url = url;
    }

    public String getUrl() {
        return url;
    }
}

