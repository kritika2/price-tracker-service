package com.pricetracker.repository;

import com.pricetracker.model.PriceHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for PriceHistory entity operations.
 */
@Repository
public interface PriceHistoryRepository extends JpaRepository<PriceHistory, UUID> {

    /**
     * Finds price history for a product.
     */
    Page<PriceHistory> findByProductIdOrderByRecordedAtDesc(UUID productId, Pageable pageable);

    /**
     * Finds price history for a product within date range.
     */
    List<PriceHistory> findByProductIdAndRecordedAtBetweenOrderByRecordedAtAsc(
            UUID productId, LocalDateTime start, LocalDateTime end);

    /**
     * Gets the latest price record for a product.
     */
    Optional<PriceHistory> findFirstByProductIdOrderByRecordedAtDesc(UUID productId);

    /**
     * Gets the lowest price for a product.
     */
    @Query("SELECT MIN(ph.price) FROM PriceHistory ph WHERE ph.product.id = :productId")
    Optional<java.math.BigDecimal> findLowestPrice(@Param("productId") UUID productId);

    /**
     * Gets the highest price for a product.
     */
    @Query("SELECT MAX(ph.price) FROM PriceHistory ph WHERE ph.product.id = :productId")
    Optional<java.math.BigDecimal> findHighestPrice(@Param("productId") UUID productId);

    /**
     * Gets the average price for a product.
     */
    @Query("SELECT AVG(ph.price) FROM PriceHistory ph WHERE ph.product.id = :productId")
    Optional<Double> findAveragePrice(@Param("productId") UUID productId);

    /**
     * Counts price records for a product.
     */
    long countByProductId(UUID productId);

    /**
     * Deletes old price history records.
     */
    void deleteByRecordedAtBefore(LocalDateTime before);
}
