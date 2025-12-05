package com.pricetracker.controller;

import com.pricetracker.dto.request.TrackProductRequest;
import com.pricetracker.dto.request.UpdateTargetPriceRequest;
import com.pricetracker.dto.response.ApiResponse;
import com.pricetracker.dto.response.PriceHistoryResponse;
import com.pricetracker.dto.response.ProductResponse;
import com.pricetracker.model.ProductStatus;
import com.pricetracker.service.PriceTrackerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for product tracking operations.
 */
@RestController
@RequestMapping("/api/products")
@Tag(name = "Products", description = "Product tracking and price monitoring APIs")
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);
    private static final int MAX_PAGE_SIZE = 100;

    private final PriceTrackerService priceTrackerService;

    public ProductController(PriceTrackerService priceTrackerService) {
        this.priceTrackerService = priceTrackerService;
    }

    @PostMapping
    @Operation(summary = "Track a new product", description = "Add a product URL to track for price changes")
    public ResponseEntity<ApiResponse<ProductResponse>> trackProduct(
            @Valid @RequestBody TrackProductRequest request) {
        log.info("Request to track product: {}", request.getUrl());
        
        ProductResponse product = priceTrackerService.trackProduct(request);
        
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(product, "Product added for tracking"));
    }

    @GetMapping("/{productId}")
    @Operation(summary = "Get product details", description = "Get details of a tracked product")
    public ResponseEntity<ApiResponse<ProductResponse>> getProduct(
            @Parameter(description = "Product ID") @PathVariable UUID productId) {
        log.debug("Request to get product: {}", productId);
        
        ProductResponse product = priceTrackerService.getProduct(productId);
        
        return ResponseEntity.ok(ApiResponse.success(product));
    }

    @GetMapping
    @Operation(summary = "List all products", description = "Get paginated list of tracked products")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getAllProducts(
            @Parameter(description = "Filter by status") @RequestParam(required = false) ProductStatus status,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort by") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "desc") String sortDir) {
        
        size = Math.min(size, MAX_PAGE_SIZE);
        Sort sort = sortDir.equalsIgnoreCase("asc") 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<ProductResponse> products;
        if (status != null) {
            products = priceTrackerService.getProductsByStatus(status, pageable);
        } else {
            products = priceTrackerService.getAllProducts(pageable);
        }

        return ResponseEntity.ok(ApiResponse.success(products));
    }

    @GetMapping("/{productId}/history")
    @Operation(summary = "Get price history", description = "Get price history for a product")
    public ResponseEntity<ApiResponse<List<PriceHistoryResponse>>> getPriceHistory(
            @Parameter(description = "Product ID") @PathVariable UUID productId,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "50") int size) {
        
        size = Math.min(size, MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(page, size);

        List<PriceHistoryResponse> history = priceTrackerService.getPriceHistory(productId, pageable);

        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @PatchMapping("/{productId}/target-price")
    @Operation(summary = "Update target price", description = "Update target price for price drop alerts")
    public ResponseEntity<ApiResponse<ProductResponse>> updateTargetPrice(
            @Parameter(description = "Product ID") @PathVariable UUID productId,
            @Valid @RequestBody UpdateTargetPriceRequest request) {
        log.info("Request to update target price for product: {}", productId);
        
        ProductResponse product = priceTrackerService.updateTargetPrice(productId, request);
        
        return ResponseEntity.ok(ApiResponse.success(product, "Target price updated"));
    }

    @PostMapping("/{productId}/refresh")
    @Operation(summary = "Refresh price", description = "Manually refresh the price for a product")
    public ResponseEntity<ApiResponse<ProductResponse>> refreshPrice(
            @Parameter(description = "Product ID") @PathVariable UUID productId) {
        log.info("Request to refresh price for product: {}", productId);
        
        ProductResponse product = priceTrackerService.refreshPrice(productId);
        
        return ResponseEntity.ok(ApiResponse.success(product, "Price refreshed"));
    }

    @PostMapping("/{productId}/pause")
    @Operation(summary = "Pause tracking", description = "Pause automatic price tracking for a product")
    public ResponseEntity<ApiResponse<ProductResponse>> pauseTracking(
            @Parameter(description = "Product ID") @PathVariable UUID productId) {
        log.info("Request to pause tracking for product: {}", productId);
        
        ProductResponse product = priceTrackerService.pauseTracking(productId);
        
        return ResponseEntity.ok(ApiResponse.success(product, "Tracking paused"));
    }

    @PostMapping("/{productId}/resume")
    @Operation(summary = "Resume tracking", description = "Resume automatic price tracking for a product")
    public ResponseEntity<ApiResponse<ProductResponse>> resumeTracking(
            @Parameter(description = "Product ID") @PathVariable UUID productId) {
        log.info("Request to resume tracking for product: {}", productId);
        
        ProductResponse product = priceTrackerService.resumeTracking(productId);
        
        return ResponseEntity.ok(ApiResponse.success(product, "Tracking resumed"));
    }

    @DeleteMapping("/{productId}")
    @Operation(summary = "Delete product", description = "Stop tracking and delete a product")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(
            @Parameter(description = "Product ID") @PathVariable UUID productId) {
        log.info("Request to delete product: {}", productId);
        
        priceTrackerService.deleteProduct(productId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Product deleted"));
    }

    @GetMapping("/alerts")
    @Operation(summary = "Get price alerts", description = "Get products that have reached target price")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getPriceAlerts() {
        List<ProductResponse> products = priceTrackerService.getProductsAtTargetPrice();
        
        return ResponseEntity.ok(ApiResponse.success(products));
    }
}
