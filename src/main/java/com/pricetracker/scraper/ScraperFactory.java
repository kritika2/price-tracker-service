package com.pricetracker.scraper;

import com.pricetracker.model.ProductSource;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Factory for selecting appropriate scraper based on URL.
 */
@Component
public class ScraperFactory {

    private final List<WebScraper> scrapers;

    public ScraperFactory(List<WebScraper> scrapers) {
        this.scrapers = scrapers;
    }

    /**
     * Gets the appropriate scraper for the given URL.
     * 
     * @param url the product URL
     * @return the scraper that supports this URL
     * @throws ScrapingException if no scraper supports the URL
     */
    public WebScraper getScraper(String url) {
        return scrapers.stream()
                .filter(scraper -> scraper.supports(url))
                .findFirst()
                .orElseThrow(() -> new ScrapingException(
                        "No scraper available for URL: " + url + 
                        ". Supported sources: Amazon, Flipkart"));
    }

    /**
     * Detects the product source from URL.
     */
    public ProductSource detectSource(String url) {
        return scrapers.stream()
                .filter(scraper -> scraper.supports(url))
                .map(WebScraper::getSource)
                .findFirst()
                .orElse(ProductSource.GENERIC);
    }

    /**
     * Checks if the URL is supported.
     */
    public boolean isSupported(String url) {
        return scrapers.stream().anyMatch(scraper -> scraper.supports(url));
    }
}

