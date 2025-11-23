package com.pricetracker.dto.response;

import com.pricetracker.model.Platform;
import com.pricetracker.model.ProductStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for product details.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Product details response")
public class ProductResponse {

    @Schema(description = "Product ID")
    private UUID id;

    @Schema(description = "Product page URL")
    private String url;

    @Schema(description = "E-commerce platform")
    private Platform platform;

    @Schema(description = "Product name")
    private String name;

    @Schema(description = "Product image URL")
    private String imageUrl;

    @Schema(description = "Current price")
    private BigDecimal currentPrice;

    @Schema(description = "Lowest recorded price")
    private BigDecimal lowestPrice;

    @Schema(description = "Highest recorded price")
    private BigDecimal highestPrice;

    @Schema(description = "Target price for alerts")
    private BigDecimal targetPrice;

    @Schema(description = "Tracking status")
    private ProductStatus status;

    @Schema(description = "Last successful scrape time")
    private LocalDateTime lastScrapedAt;

    @Schema(description = "When tracking started")
    private LocalDateTime createdAt;

    @Schema(description = "Whether price is at or below target")
    private Boolean atTargetPrice;

    @Schema(description = "Price drop percentage from highest")
    private BigDecimal dropPercentage;
}
