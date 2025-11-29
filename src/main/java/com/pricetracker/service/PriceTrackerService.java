package com.pricetracker.service;

import com.pricetracker.dto.request.TrackProductRequest;
import com.pricetracker.dto.request.UpdateTargetPriceRequest;
import com.pricetracker.dto.response.PriceHistoryResponse;
import com.pricetracker.dto.response.ProductResponse;
import com.pricetracker.exception.ProductAlreadyTrackedException;
import com.pricetracker.exception.ProductNotFoundException;
import com.pricetracker.mapper.ProductMapper;
import com.pricetracker.model.PriceHistory;
import com.pricetracker.model.ProductStatus;
import com.pricetracker.model.TrackedProduct;
import com.pricetracker.repository.PriceHistoryRepository;
import com.pricetracker.repository.TrackedProductRepository;
import com.pricetracker.scraper.ScrapedProductData;
import com.pricetracker.scraper.ScraperFactory;
import com.pricetracker.scraper.ScrapingException;
import com.pricetracker.scraper.WebScraper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for price tracking operations.
 */
@Service
@Transactional(readOnly = true)
public class PriceTrackerService {

    private static final Logger log = LoggerFactory.getLogger(PriceTrackerService.class);

    private final TrackedProductRepository productRepository;
    private final PriceHistoryRepository priceHistoryRepository;
    private final ScraperFactory scraperFactory;
    private final ProductMapper productMapper;

    public PriceTrackerService(TrackedProductRepository productRepository,
                               PriceHistoryRepository priceHistoryRepository,
                               ScraperFactory scraperFactory,
                               ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.priceHistoryRepository = priceHistoryRepository;
        this.scraperFactory = scraperFactory;
        this.productMapper = productMapper;
    }

    /**
     * Adds a product to track.
     */
    @Transactional
    public ProductResponse trackProduct(TrackProductRequest request) {
        log.info("Adding product to track: {}", request.getUrl());

        // Check if already tracking
        if (productRepository.existsByUrl(request.getUrl())) {
            throw new ProductAlreadyTrackedException(request.getUrl());
        }

        // Scrape initial data
        WebScraper scraper = scraperFactory.getScraperForPlatform(request.getPlatform());
        ScrapedProductData scrapedData = scraper.scrape(request.getUrl());

        // Create tracked product
        TrackedProduct product = TrackedProduct.builder()
                .url(request.getUrl())
                .platform(request.getPlatform())
                .name(scrapedData.getName())
                .imageUrl(scrapedData.getImageUrl())
                .currentPrice(scrapedData.getPrice())
                .lowestPrice(scrapedData.getPrice())
                .highestPrice(scrapedData.getPrice())
                .targetPrice(request.getTargetPrice())
                .status(ProductStatus.ACTIVE)
                .build();
        product.markSuccess();

        // Add initial price history
        PriceHistory priceRecord = PriceHistory.create(product, scrapedData.getPrice(), scrapedData.isInStock());
        product.addPriceRecord(priceRecord);

        TrackedProduct saved = productRepository.save(product);
        log.info("Product added: {} (ID: {})", saved.getName(), saved.getId());

        return productMapper.toResponse(saved);
    }

    /**
     * Gets a product by ID.
     */
    public ProductResponse getProduct(UUID productId) {
        TrackedProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        return productMapper.toResponse(product);
    }

    /**
     * Lists all tracked products with pagination.
     */
    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(productMapper::toResponse);
    }

    /**
     * Lists products by status.
     */
    public Page<ProductResponse> getProductsByStatus(ProductStatus status, Pageable pageable) {
        return productRepository.findByStatus(status, pageable)
                .map(productMapper::toResponse);
    }

    /**
     * Gets price history for a product.
     */
    public List<PriceHistoryResponse> getPriceHistory(UUID productId, Pageable pageable) {
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException(productId);
        }

        return priceHistoryRepository.findByProductIdOrderByRecordedAtDesc(productId, pageable)
                .getContent()
                .stream()
                .map(productMapper::toPriceHistoryResponse)
                .collect(Collectors.toList());
    }

    /**
     * Updates target price for a product.
     */
    @Transactional
    public ProductResponse updateTargetPrice(UUID productId, UpdateTargetPriceRequest request) {
        TrackedProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        product.setTargetPrice(request.getTargetPrice());
        TrackedProduct saved = productRepository.save(product);

        log.info("Updated target price for product {}: {}", productId, request.getTargetPrice());
        return productMapper.toResponse(saved);
    }

    /**
     * Refreshes price for a product.
     */
    @Transactional
    public ProductResponse refreshPrice(UUID productId) {
        TrackedProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        try {
            WebScraper scraper = scraperFactory.getScraperForPlatform(product.getPlatform());
            ScrapedProductData scrapedData = scraper.scrape(product.getUrl());

            // Update product
            product.setName(scrapedData.getName());
            product.setImageUrl(scrapedData.getImageUrl());
            product.updatePriceStats(scrapedData.getPrice());
            product.markSuccess();

            // Add price history
            PriceHistory priceRecord = PriceHistory.create(product, scrapedData.getPrice(), scrapedData.isInStock());
            product.addPriceRecord(priceRecord);

            TrackedProduct saved = productRepository.save(product);
            log.info("Refreshed price for product {}: {}", productId, scrapedData.getPrice());

            return productMapper.toResponse(saved);

        } catch (ScrapingException e) {
            product.markFailure(e.getMessage());
            productRepository.save(product);
            throw e;
        }
    }

    /**
     * Pauses tracking for a product.
     */
    @Transactional
    public ProductResponse pauseTracking(UUID productId) {
        TrackedProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        product.setStatus(ProductStatus.PAUSED);
        TrackedProduct saved = productRepository.save(product);

        log.info("Paused tracking for product: {}", productId);
        return productMapper.toResponse(saved);
    }

    /**
     * Resumes tracking for a product.
     */
    @Transactional
    public ProductResponse resumeTracking(UUID productId) {
        TrackedProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        product.setStatus(ProductStatus.ACTIVE);
        product.setFailureCount(0);
        TrackedProduct saved = productRepository.save(product);

        log.info("Resumed tracking for product: {}", productId);
        return productMapper.toResponse(saved);
    }

    /**
     * Deletes a tracked product.
     */
    @Transactional
    public void deleteProduct(UUID productId) {
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException(productId);
        }

        productRepository.deleteById(productId);
        log.info("Deleted product: {}", productId);
    }

    /**
     * Gets products at or below target price.
     */
    public List<ProductResponse> getProductsAtTargetPrice() {
        return productRepository.findProductsAtTargetPrice()
                .stream()
                .map(productMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Gets all active products for scheduled scraping.
     */
    public List<TrackedProduct> getActiveProducts() {
        return productRepository.findByStatus(ProductStatus.ACTIVE);
    }
}

