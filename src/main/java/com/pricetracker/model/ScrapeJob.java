package com.pricetracker.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity representing a scrape job/request.
 */
@Entity
@Table(name = "scrape_jobs", indexes = {
    @Index(name = "idx_scrape_job_status", columnList = "status"),
    @Index(name = "idx_scrape_job_created", columnList = "createdAt")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScrapeJob {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /**
     * URL to scrape.
     */
    @Column(name = "url", nullable = false, length = 2048)
    private String url;

    /**
     * Job status.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private JobStatus status = JobStatus.PENDING;

    /**
     * Associated product (if any).
     */
    @Column(name = "product_id")
    private UUID productId;

    /**
     * Error message if failed.
     */
    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    /**
     * Number of retry attempts.
     */
    @Column(name = "retry_count")
    @Builder.Default
    private Integer retryCount = 0;

    /**
     * Job creation time.
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Job start time.
     */
    @Column(name = "started_at")
    private LocalDateTime startedAt;

    /**
     * Job completion time.
     */
    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    /**
     * Marks job as started.
     */
    public void markStarted() {
        this.status = JobStatus.PROCESSING;
        this.startedAt = LocalDateTime.now();
    }

    /**
     * Marks job as completed successfully.
     */
    public void markCompleted(UUID productId) {
        this.status = JobStatus.COMPLETED;
        this.productId = productId;
        this.completedAt = LocalDateTime.now();
    }

    /**
     * Marks job as failed.
     */
    public void markFailed(String errorMessage) {
        this.status = JobStatus.FAILED;
        this.errorMessage = errorMessage;
        this.completedAt = LocalDateTime.now();
        this.retryCount++;
    }
}
