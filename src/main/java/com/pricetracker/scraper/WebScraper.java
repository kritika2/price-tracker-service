package com.pricetracker.scraper;

import com.pricetracker.model.Platform;

/**
 * Interface for web scrapers.
 */
public interface WebScraper {

    /**
     * Scrapes product data from the given URL.
     *
     * @param url the product page URL
     * @return scraped product data
     * @throws ScrapingException if scraping fails
     */
    ScrapedProductData scrape(String url) throws ScrapingException;

    /**
     * Returns the platform this scraper supports.
     */
    Platform getSupportedPlatform();

    /**
     * Checks if this scraper can handle the given URL.
     */
    boolean canHandle(String url);
}
