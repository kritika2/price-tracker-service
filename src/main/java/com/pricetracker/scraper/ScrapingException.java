package com.pricetracker.scraper;

/**
 * Exception thrown when web scraping fails.
 */
public class ScrapingException extends RuntimeException {

    private final String url;
    private final int statusCode;

    public ScrapingException(String message) {
        super(message);
        this.url = null;
        this.statusCode = 0;
    }

    public ScrapingException(String message, Throwable cause) {
        super(message, cause);
        this.url = null;
        this.statusCode = 0;
    }

    public ScrapingException(String url, int statusCode, String message) {
        super(message);
        this.url = url;
        this.statusCode = statusCode;
    }

    public ScrapingException(String url, String message, Throwable cause) {
        super(message, cause);
        this.url = url;
        this.statusCode = 0;
    }

    public String getUrl() {
        return url;
    }

    public int getStatusCode() {
        return statusCode;
    }
}

