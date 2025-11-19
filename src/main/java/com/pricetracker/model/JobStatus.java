package com.pricetracker.model;

/**
 * Enumeration representing the status of a scrape job.
 */
public enum JobStatus {
    
    /**
     * Job is queued and waiting to be processed.
     */
    PENDING,
    
    /**
     * Job is currently being processed.
     */
    PROCESSING,
    
    /**
     * Job completed successfully.
     */
    COMPLETED,
    
    /**
     * Job failed.
     */
    FAILED
}

