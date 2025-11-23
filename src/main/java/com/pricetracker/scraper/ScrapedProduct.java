package com.pricetracker.scraper;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO representing scraped product data.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScrapedProduct {

    private String name;
    private BigDecimal currentPrice;
    private BigDecimal originalPrice;
    private String currency;
    private String imageUrl;
    private Double rating;
    private Integer reviewCount;
    private Boolean inStock;

    /**
     * Checks if essential data was scraped.
     */
    public boolean isValid() {
        return name != null && !name.isBlank() && currentPrice != null;
    }
}

