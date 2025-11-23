package com.pricetracker.dto.request;

import com.pricetracker.model.ProductStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request to update a tracked product.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to update product settings")
public class UpdateProductRequest {

    @DecimalMin(value = "0.01", message = "Target price must be positive")
    @Digits(integer = 15, fraction = 2, message = "Invalid price format")
    @Schema(description = "Target price for alerts", example = "299.99")
    private BigDecimal targetPrice;

    @Schema(description = "Tracking status", example = "ACTIVE")
    private ProductStatus status;
}

