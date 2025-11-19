package com.pricetracker.model;

/**
 * Status of a scrape job.
 */
public enum ScrapeStatus {
    
    /**
     * Job is queued for processing.
     */
    PENDING,
    
    /**
     * Job is currently running.
     */
    IN_PROGRESS,
    
    /**
     * Job completed successfully.
     */
    COMPLETED,
    
    /**
     * Job failed.
     */
    FAILED
}

