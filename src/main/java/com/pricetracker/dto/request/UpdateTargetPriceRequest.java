package com.pricetracker.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO for updating target price.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to update target price for alerts")
public class UpdateTargetPriceRequest {

    @NotNull(message = "Target price is required")
    @Positive(message = "Target price must be positive")
    @Schema(description = "New target price", example = "799.00")
    private BigDecimal targetPrice;
}

