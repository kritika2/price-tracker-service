package com.pricetracker.mapper;

import com.pricetracker.dto.response.PriceHistoryResponse;
import com.pricetracker.dto.response.ProductResponse;
import com.pricetracker.model.PriceHistory;
import com.pricetracker.model.TrackedProduct;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Mapper for converting between entities and DTOs.
 */
@Component
public class ProductMapper {

    /**
     * Converts TrackedProduct entity to ProductResponse DTO.
     */
    public ProductResponse toResponse(TrackedProduct product) {
        return ProductResponse.builder()
                .id(product.getId())
                .url(product.getUrl())
                .platform(product.getPlatform())
                .name(product.getName())
                .imageUrl(product.getImageUrl())
                .currentPrice(product.getCurrentPrice())
                .lowestPrice(product.getLowestPrice())
                .highestPrice(product.getHighestPrice())
                .targetPrice(product.getTargetPrice())
                .status(product.getStatus())
                .lastScrapedAt(product.getLastScrapedAt())
                .createdAt(product.getCreatedAt())
                .atTargetPrice(product.isPriceAtTarget())
                .dropPercentage(calculateDropPercentage(product))
                .build();
    }

    /**
     * Converts PriceHistory entity to PriceHistoryResponse DTO.
     */
    public PriceHistoryResponse toPriceHistoryResponse(PriceHistory priceHistory) {
        return PriceHistoryResponse.builder()
                .id(priceHistory.getId())
                .price(priceHistory.getPrice())
                .currency(priceHistory.getCurrency())
                .inStock(priceHistory.getInStock())
                .recordedAt(priceHistory.getRecordedAt())
                .build();
    }

    /**
     * Calculates percentage drop from highest price.
     */
    private BigDecimal calculateDropPercentage(TrackedProduct product) {
        if (product.getHighestPrice() == null || product.getCurrentPrice() == null) {
            return null;
        }
        
        if (product.getHighestPrice().compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal difference = product.getHighestPrice().subtract(product.getCurrentPrice());
        return difference
                .multiply(BigDecimal.valueOf(100))
                .divide(product.getHighestPrice(), 2, RoundingMode.HALF_UP);
    }
}
