package com.pricetracker.scraper;

import com.pricetracker.model.ProductSource;

/**
 * Interface for web scrapers.
 */
public interface WebScraper {

    /**
     * Scrapes product data from URL.
     * 
     * @param url the product URL
     * @return scraped product data
     * @throws ScrapingException if scraping fails
     */
    ScrapedProduct scrape(String url) throws ScrapingException;

    /**
     * Checks if this scraper supports the given URL.
     * 
     * @param url the URL to check
     * @return true if supported
     */
    boolean supports(String url);

    /**
     * Gets the product source this scraper handles.
     */
    ProductSource getSource();
}

