package com.pricetracker.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Random;

/**
 * Configuration for web scraping settings.
 */
@Configuration
@ConfigurationProperties(prefix = "scraper")
public class ScraperConfig {

    private List<String> userAgents;
    private int requestDelayMs = 1000;
    private int timeoutMs = 10000;
    private int maxRetries = 3;

    private final Random random = new Random();

    public List<String> getUserAgents() {
        return userAgents;
    }

    public void setUserAgents(List<String> userAgents) {
        this.userAgents = userAgents;
    }

    public int getRequestDelayMs() {
        return requestDelayMs;
    }

    public void setRequestDelayMs(int requestDelayMs) {
        this.requestDelayMs = requestDelayMs;
    }

    public int getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(int timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(int maxRetries) {
        this.maxRetries = maxRetries;
    }

    /**
     * Returns a random user agent from the configured list.
     */
    public String getRandomUserAgent() {
        if (userAgents == null || userAgents.isEmpty()) {
            return "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36";
        }
        return userAgents.get(random.nextInt(userAgents.size()));
    }
}

