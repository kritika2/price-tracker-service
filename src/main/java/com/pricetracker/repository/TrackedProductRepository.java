package com.pricetracker.repository;

import com.pricetracker.model.Platform;
import com.pricetracker.model.ProductStatus;
import com.pricetracker.model.TrackedProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for TrackedProduct entity operations.
 */
@Repository
public interface TrackedProductRepository extends JpaRepository<TrackedProduct, UUID> {

    /**
     * Finds a product by URL.
     */
    Optional<TrackedProduct> findByUrl(String url);

    /**
     * Checks if a product with the given URL exists.
     */
    boolean existsByUrl(String url);

    /**
     * Finds all products with the given status.
     */
    Page<TrackedProduct> findByStatus(ProductStatus status, Pageable pageable);

    /**
     * Finds all products for a platform.
     */
    Page<TrackedProduct> findByPlatform(Platform platform, Pageable pageable);

    /**
     * Finds all active products for scheduled scraping.
     */
    List<TrackedProduct> findByStatus(ProductStatus status);

    /**
     * Finds products where current price is at or below target.
     */
    @Query("SELECT p FROM TrackedProduct p WHERE p.targetPrice IS NOT NULL " +
           "AND p.currentPrice IS NOT NULL AND p.currentPrice <= p.targetPrice")
    List<TrackedProduct> findProductsAtTargetPrice();

    /**
     * Finds a product with its price history.
     */
    @Query("SELECT p FROM TrackedProduct p LEFT JOIN FETCH p.priceHistory WHERE p.id = :id")
    Optional<TrackedProduct> findByIdWithPriceHistory(@Param("id") UUID id);

    /**
     * Counts products by status.
     */
    long countByStatus(ProductStatus status);

    /**
     * Counts products by platform.
     */
    long countByPlatform(Platform platform);
}

