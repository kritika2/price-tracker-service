package com.pricetracker.dto.request;

import com.pricetracker.model.Platform;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;

/**
 * Request DTO for adding a product to track.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to add a product for price tracking")
public class TrackProductRequest {

    @NotBlank(message = "URL is required")
    @URL(message = "Invalid URL format")
    @Schema(description = "Product page URL", example = "https://www.amazon.in/dp/B08N5WRWNW")
    private String url;

    @NotNull(message = "Platform is required")
    @Schema(description = "E-commerce platform", example = "AMAZON")
    private Platform platform;

    @Positive(message = "Target price must be positive")
    @Schema(description = "Target price for alerts (optional)", example = "999.00")
    private BigDecimal targetPrice;
}
