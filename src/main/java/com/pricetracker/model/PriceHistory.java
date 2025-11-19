package com.pricetracker.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity representing a price snapshot at a point in time.
 */
@Entity
@Table(name = "price_history", indexes = {
    @Index(name = "idx_price_history_product", columnList = "product_id"),
    @Index(name = "idx_price_history_recorded_at", columnList = "recordedAt")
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
     * Associated product.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /**
     * Price at this point in time.
     */
    @Column(name = "price", nullable = false, precision = 19, scale = 4)
    private BigDecimal price;

    /**
     * Original price at this point.
     */
    @Column(name = "original_price", precision = 19, scale = 4)
    private BigDecimal originalPrice;

    /**
     * Whether product was in stock.
     */
    @Column(name = "in_stock")
    private Boolean inStock;

    /**
     * When this price was recorded.
     */
    @CreationTimestamp
    @Column(name = "recorded_at", nullable = false, updatable = false)
    private LocalDateTime recordedAt;

    /**
     * Creates a price history record from current product state.
     */
    public static PriceHistory fromProduct(Product product) {
        return PriceHistory.builder()
                .product(product)
                .price(product.getCurrentPrice())
                .originalPrice(product.getOriginalPrice())
                .inStock(product.getInStock())
                .build();
    }
}
