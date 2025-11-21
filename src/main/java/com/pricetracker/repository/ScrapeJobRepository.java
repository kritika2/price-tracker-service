package com.pricetracker.repository;

import com.pricetracker.model.JobStatus;
import com.pricetracker.model.ScrapeJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for ScrapeJob entity operations.
 */
@Repository
public interface ScrapeJobRepository extends JpaRepository<ScrapeJob, UUID> {

    /**
     * Finds jobs by status.
     */
    Page<ScrapeJob> findByStatus(JobStatus status, Pageable pageable);

    /**
     * Finds pending jobs.
     */
    List<ScrapeJob> findByStatusOrderByCreatedAtAsc(JobStatus status);

    /**
     * Counts jobs by status.
     */
    long countByStatus(JobStatus status);
}
