package com.pricetracker.scraper;

import com.pricetracker.model.Platform;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Factory for getting the appropriate scraper for a URL or platform.
 */
@Component
public class ScraperFactory {

    private final Map<Platform, WebScraper> scrapersByPlatform;
    private final List<WebScraper> allScrapers;

    public ScraperFactory(List<WebScraper> scrapers) {
        this.allScrapers = scrapers;
        this.scrapersByPlatform = scrapers.stream()
                .collect(Collectors.toMap(
                        WebScraper::getSupportedPlatform,
                        Function.identity()
                ));
    }

    /**
     * Gets a scraper for the given platform.
     */
    public WebScraper getScraperForPlatform(Platform platform) {
        WebScraper scraper = scrapersByPlatform.get(platform);
        if (scraper == null) {
            throw new IllegalArgumentException("No scraper available for platform: " + platform);
        }
        return scraper;
    }

    /**
     * Gets a scraper that can handle the given URL.
     */
    public WebScraper getScraperForUrl(String url) {
        return allScrapers.stream()
                .filter(s -> s.canHandle(url))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No scraper available for URL: " + url));
    }

    /**
     * Detects the platform from a URL.
     */
    public Platform detectPlatform(String url) {
        return allScrapers.stream()
                .filter(s -> s.canHandle(url))
                .map(WebScraper::getSupportedPlatform)
                .findFirst()
                .orElse(Platform.GENERIC);
    }

    /**
     * Checks if any scraper can handle the given URL.
     */
    public boolean canScrape(String url) {
        return allScrapers.stream().anyMatch(s -> s.canHandle(url));
    }
}
