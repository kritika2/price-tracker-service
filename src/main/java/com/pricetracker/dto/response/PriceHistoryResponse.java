package com.pricetracker.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for price history record.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Price history record")
public class PriceHistoryResponse {

    @Schema(description = "Record ID")
    private UUID id;

    @Schema(description = "Price at the time")
    private BigDecimal price;

    @Schema(description = "Currency code")
    private String currency;

    @Schema(description = "Was in stock")
    private Boolean inStock;

    @Schema(description = "When recorded")
    private LocalDateTime recordedAt;
}
