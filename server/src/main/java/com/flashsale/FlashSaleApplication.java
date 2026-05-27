// server/src/main/java/com/flashsale/FlashSaleApplication.java

package com.flashsale;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main entry point for the Flash Sale Inventory Management System.
 * * Enabled features:
 * - @EnableAsync: Required for asynchronous processing (e.g., sending email/SMS notifications in Phase 8).
 * - @EnableScheduling: Required for scheduled tasks (e.g., queue manager polling and token bucket replenishment).
 * - @EnableCaching: Required for Redis-backed caching of heavily read static data (e.g., product catalog).
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
@EnableCaching
public class FlashSaleApplication {

    public static void main(String[] args) {
        SpringApplication.run(FlashSaleApplication.class, args);
    }
    
}