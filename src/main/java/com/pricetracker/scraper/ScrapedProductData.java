package com.pricetracker.scraper;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Data extracted from a product page.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScrapedProductData {

    /**
     * Product name/title.
     */
    private String name;

    /**
     * Current price.
     */
    private BigDecimal price;

    /**
     * Product image URL.
     */
    private String imageUrl;

    /**
     * Whether the product is in stock.
     */
    @Builder.Default
    private boolean inStock = true;

    /**
     * Currency code.
     */
    @Builder.Default
    private String currency = "INR";

    /**
     * Rating (if available).
     */
    private Double rating;

    /**
     * Number of reviews (if available).
     */
    private Integer reviewCount;
}

