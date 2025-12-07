package com.pricetracker.scheduler;

import com.pricetracker.model.PriceHistory;
import com.pricetracker.model.TrackedProduct;
import com.pricetracker.repository.TrackedProductRepository;
import com.pricetracker.scraper.ScrapedProductData;
import com.pricetracker.scraper.ScraperFactory;
import com.pricetracker.scraper.ScrapingException;
import com.pricetracker.scraper.WebScraper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Scheduler for automatic price updates.
 * 
 * Periodically scrapes all active products to update their prices
 * and maintain price history.
 */
@Component
public class PriceUpdateScheduler {

    private static final Logger log = LoggerFactory.getLogger(PriceUpdateScheduler.class);

    private final TrackedProductRepository productRepository;
    private final ScraperFactory scraperFactory;

    @Value("${scheduler.price-update.enabled:true}")
    private boolean schedulerEnabled;

    public PriceUpdateScheduler(TrackedProductRepository productRepository,
                                ScraperFactory scraperFactory) {
        this.productRepository = productRepository;
        this.scraperFactory = scraperFactory;
    }

    /**
     * Scheduled job to update prices for all active products.
     * Runs every 6 hours by default.
     */
    @Scheduled(cron = "${scheduler.price-update.cron:0 0 */6 * * *}")
    @Transactional
    public void updatePrices() {
        if (!schedulerEnabled) {
            log.debug("Price update scheduler is disabled");
            return;
        }

        log.info("Starting scheduled price update job");

        List<TrackedProduct> activeProducts = productRepository.findByStatus(
                com.pricetracker.model.ProductStatus.ACTIVE);

        log.info("Found {} active products to update", activeProducts.size());

        int successCount = 0;
        int failureCount = 0;

        for (TrackedProduct product : activeProducts) {
            try {
                updateProductPrice(product);
                successCount++;
            } catch (Exception e) {
                log.error("Failed to update price for product {}: {}", 
                        product.getId(), e.getMessage());
                failureCount++;
            }

            // Add delay between requests to be respectful
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        log.info("Scheduled price update completed: {} success, {} failures", 
                successCount, failureCount);
    }

    /**
     * Updates price for a single product.
     */
    private void updateProductPrice(TrackedProduct product) {
        log.debug("Updating price for product: {}", product.getId());

        try {
            WebScraper scraper = scraperFactory.getScraperForPlatform(product.getPlatform());
            ScrapedProductData scrapedData = scraper.scrape(product.getUrl());

            // Update product details
            product.setName(scrapedData.getName());
            product.setImageUrl(scrapedData.getImageUrl());
            
            // Check if price changed
            boolean priceChanged = product.getCurrentPrice() == null ||
                    product.getCurrentPrice().compareTo(scrapedData.getPrice()) != 0;

            product.updatePriceStats(scrapedData.getPrice());
            product.markSuccess();

            // Add price history record
            PriceHistory priceRecord = PriceHistory.create(
                    product, scrapedData.getPrice(), scrapedData.isInStock());
            product.addPriceRecord(priceRecord);

            productRepository.save(product);

            if (priceChanged) {
                log.info("Price changed for {}: {}", product.getName(), scrapedData.getPrice());
                
                // Check if price target reached
                if (product.isPriceAtTarget()) {
                    log.info("🎯 PRICE ALERT: {} is now at target price!", product.getName());
                    // Here you could trigger notifications (email, webhook, etc.)
                }
            }

        } catch (ScrapingException e) {
            product.markFailure(e.getMessage());
            productRepository.save(product);
            throw e;
        }
    }
}

