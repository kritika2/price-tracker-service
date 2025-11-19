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
 * Entity representing a tracked product from an e-commerce website.
 */
@Entity
@Table(name = "products", indexes = {
    @Index(name = "idx_product_url", columnList = "url"),
    @Index(name = "idx_product_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /**
     * URL of the product page.
     */
    @Column(name = "url", nullable = false, length = 2048, unique = true)
    private String url;

    /**
     * Product name/title.
     */
    @Column(name = "name", length = 500)
    private String name;

    /**
     * Current price.
     */
    @Column(name = "current_price", precision = 19, scale = 4)
    private BigDecimal currentPrice;

    /**
     * Original/list price (before discount).
     */
    @Column(name = "original_price", precision = 19, scale = 4)
    private BigDecimal originalPrice;

    /**
     * Currency code (e.g., USD, INR).
     */
    @Column(name = "currency", length = 10)
    @Builder.Default
    private String currency = "INR";

    /**
     * Product image URL.
     */
    @Column(name = "image_url", length = 2048)
    private String imageUrl;

    /**
     * Product rating (0-5).
     */
    @Column(name = "rating")
    private Double rating;

    /**
     * Number of reviews.
     */
    @Column(name = "review_count")
    private Integer reviewCount;

    /**
     * Whether product is in stock.
     */
    @Column(name = "in_stock")
    @Builder.Default
    private Boolean inStock = true;

    /**
     * Source website (e.g., AMAZON, FLIPKART).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 50)
    private ProductSource source;

    /**
     * Tracking status.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private TrackingStatus status = TrackingStatus.ACTIVE;

    /**
     * Target price for alerts.
     */
    @Column(name = "target_price", precision = 19, scale = 4)
    private BigDecimal targetPrice;

    /**
     * Price history records.
     */
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PriceHistory> priceHistory = new ArrayList<>();

    /**
     * Last successful scrape time.
     */
    @Column(name = "last_scraped_at")
    private LocalDateTime lastScrapedAt;

    /**
     * Number of consecutive scrape failures.
     */
    @Column(name = "scrape_failures")
    @Builder.Default
    private Integer scrapeFailures = 0;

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
     * Checks if current price is at or below target.
     */
    public boolean isPriceAtTarget() {
        return targetPrice != null && currentPrice != null 
                && currentPrice.compareTo(targetPrice) <= 0;
    }

    /**
     * Calculates discount percentage.
     */
    public Double getDiscountPercentage() {
        if (originalPrice == null || currentPrice == null || originalPrice.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }
        return originalPrice.subtract(currentPrice)
                .divide(originalPrice, 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .doubleValue();
    }
}
