package com.pricetracker.scraper;

/**
 * Exception thrown when web scraping fails.
 */
public class ScrapingException extends RuntimeException {

    private final String url;
    private final String reason;

    public ScrapingException(String message) {
        super(message);
        this.url = null;
        this.reason = message;
    }

    public ScrapingException(String url, String reason) {
        super("Failed to scrape " + url + ": " + reason);
        this.url = url;
        this.reason = reason;
    }

    public ScrapingException(String url, String reason, Throwable cause) {
        super("Failed to scrape " + url + ": " + reason, cause);
        this.url = url;
        this.reason = reason;
    }

    public String getUrl() {
        return url;
    }

    public String getReason() {
        return reason;
    }
}
