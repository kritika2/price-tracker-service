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
import java.util.UUID;

/**
 * Repository for PriceHistory entity operations.
 */
@Repository
public interface PriceHistoryRepository extends JpaRepository<PriceHistory, UUID> {

    /**
     * Finds price history for a product ordered by date descending.
     */
    Page<PriceHistory> findByProductIdOrderByRecordedAtDesc(UUID productId, Pageable pageable);

    /**
     * Finds price history for a product within a date range.
     */
    @Query("SELECT ph FROM PriceHistory ph WHERE ph.product.id = :productId " +
           "AND ph.recordedAt BETWEEN :startDate AND :endDate ORDER BY ph.recordedAt DESC")
    List<PriceHistory> findByProductIdAndDateRange(
            @Param("productId") UUID productId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Finds the latest price record for a product.
     */
    @Query("SELECT ph FROM PriceHistory ph WHERE ph.product.id = :productId " +
           "ORDER BY ph.recordedAt DESC LIMIT 1")
    PriceHistory findLatestByProductId(@Param("productId") UUID productId);

    /**
     * Deletes all price history for a product.
     */
    void deleteByProductId(UUID productId);

    /**
     * Counts price records for a product.
     */
    long countByProductId(UUID productId);
}
