package com.pricetracker.repository;

import com.pricetracker.model.Product;
import com.pricetracker.model.ProductSource;
import com.pricetracker.model.TrackingStatus;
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
 * Repository for Product entity operations.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {

    /**
     * Finds product by URL.
     */
    Optional<Product> findByUrl(String url);

    /**
     * Checks if product exists by URL.
     */
    boolean existsByUrl(String url);

    /**
     * Finds products by tracking status.
     */
    Page<Product> findByStatus(TrackingStatus status, Pageable pageable);

    /**
     * Finds products by source.
     */
    Page<Product> findBySource(ProductSource source, Pageable pageable);

    /**
     * Finds all active products for price checking.
     */
    List<Product> findByStatus(TrackingStatus status);

    /**
     * Finds products where current price is at or below target.
     */
    @Query("SELECT p FROM Product p WHERE p.status = :status AND p.targetPrice IS NOT NULL AND p.currentPrice <= p.targetPrice")
    List<Product> findProductsAtTargetPrice(@Param("status") TrackingStatus status);

    /**
     * Finds products with price drop (current < original).
     */
    @Query("SELECT p FROM Product p WHERE p.status = :status AND p.currentPrice < p.originalPrice")
    List<Product> findProductsWithDiscount(@Param("status") TrackingStatus status);

    /**
     * Counts products by status.
     */
    long countByStatus(TrackingStatus status);

    /**
     * Counts products by source.
     */
    long countBySource(ProductSource source);
}
