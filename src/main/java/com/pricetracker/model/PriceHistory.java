package com.pricetracker.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity representing a historical price record for a tracked product.
 */
@Entity
@Table(name = "price_history", indexes = {
    @Index(name = "idx_price_product", columnList = "product_id"),
    @Index(name = "idx_price_recorded_at", columnList = "recordedAt")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /**
     * The tracked product this record belongs to.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private TrackedProduct product;

    /**
     * Price at the time of recording.
     */
    @Column(name = "price", nullable = false, precision = 19, scale = 4)
    private BigDecimal price;

    /**
     * Currency code (e.g., INR, USD).
     */
    @Column(name = "currency", length = 3)
    @Builder.Default
    private String currency = "INR";

    /**
     * Whether the product was in stock.
     */
    @Column(name = "in_stock")
    @Builder.Default
    private Boolean inStock = true;

    /**
     * When this price was recorded.
     */
    @CreationTimestamp
    @Column(name = "recorded_at", nullable = false, updatable = false)
    private LocalDateTime recordedAt;

    /**
     * Creates a price history record for a product.
     */
    public static PriceHistory create(TrackedProduct product, BigDecimal price, boolean inStock) {
        return PriceHistory.builder()
                .product(product)
                .price(price)
                .inStock(inStock)
                .build();
    }
}
