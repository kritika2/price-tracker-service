package com.pricetracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main entry point for the Price Tracker Service.
 * 
 * This application provides:
 * - Web scraping for e-commerce product prices
 * - Price history tracking and monitoring
 * - Scheduled price updates
 * - Price drop alerts
 * 
 * @author Kritika Jain
 * @version 1.0.0
 */
@SpringBootApplication
@EnableScheduling
public class PriceTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(PriceTrackerApplication.class, args);
    }

}
