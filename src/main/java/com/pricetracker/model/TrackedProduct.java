package com.pricetracker.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entity representing a product being tracked for price changes.
 */
@Entity
@Table(name = "tracked_products", indexes = {
    @Index(name = "idx_product_url", columnList = "url"),
    @Index(name = "idx_product_status", columnList = "status"),
    @Index(name = "idx_product_platform", columnList = "platform")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrackedProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /**
     * URL of the product page to scrape.
     */
    @Column(name = "url", nullable = false, length = 2048)
    private String url;

    /**
     * E-commerce platform.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "platform", nullable = false, length = 20)
    private Platform platform;

    /**
     * Product name extracted from the page.
     */
    @Column(name = "name", length = 500)
    private String name;

    /**
     * Product image URL.
     */
    @Column(name = "image_url", length = 2048)
    private String imageUrl;

    /**
     * Current price of the product.
     */
    @Column(name = "current_price", precision = 19, scale = 4)
    private BigDecimal currentPrice;

    /**
     * Lowest price ever recorded.
     */
    @Column(name = "lowest_price", precision = 19, scale = 4)
    private BigDecimal lowestPrice;

    /**
     * Highest price ever recorded.
     */
    @Column(name = "highest_price", precision = 19, scale = 4)
    private BigDecimal highestPrice;

    /**
     * Target price for alerts (notify when price drops below this).
     */
    @Column(name = "target_price", precision = 19, scale = 4)
    private BigDecimal targetPrice;

    /**
     * Current status of tracking.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private ProductStatus status = ProductStatus.ACTIVE;

    /**
     * Number of consecutive scrape failures.
     */
    @Column(name = "failure_count")
    @Builder.Default
    private Integer failureCount = 0;

    /**
     * Last error message if any.
     */
    @Column(name = "last_error", length = 1000)
    private String lastError;

    /**
     * When the product was last successfully scraped.
     */
    @Column(name = "last_scraped_at")
    private LocalDateTime lastScrapedAt;

    /**
     * Price history records.
     */
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<PriceHistory> priceHistory = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Adds a price history record.
     */
    public void addPriceRecord(PriceHistory record) {
        priceHistory.add(record);
        record.setProduct(this);
    }

    /**
     * Updates price statistics.
     */
    public void updatePriceStats(BigDecimal newPrice) {
        this.currentPrice = newPrice;
        
        if (this.lowestPrice == null || newPrice.compareTo(this.lowestPrice) < 0) {
            this.lowestPrice = newPrice;
        }
        
        if (this.highestPrice == null || newPrice.compareTo(this.highestPrice) > 0) {
            this.highestPrice = newPrice;
        }
    }

    /**
     * Checks if current price is at or below target.
     */
    public boolean isPriceAtTarget() {
        return targetPrice != null && currentPrice != null 
                && currentPrice.compareTo(targetPrice) <= 0;
    }

    /**
     * Resets failure count on successful scrape.
     */
    public void markSuccess() {
        this.failureCount = 0;
        this.lastError = null;
        this.status = ProductStatus.ACTIVE;
        this.lastScrapedAt = LocalDateTime.now();
    }

    /**
     * Increments failure count and updates status if needed.
     */
    public void markFailure(String error) {
        this.failureCount++;
        this.lastError = error;
        if (this.failureCount >= 5) {
            this.status = ProductStatus.ERROR;
        }
    }
}

