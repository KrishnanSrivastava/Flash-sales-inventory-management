// server/src/main/java/com/flashsale/queue/QueueScheduler.java

package com.flashsale.queue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Background worker that continuously processes the queue.
 * Controls the flow of traffic to the inventory/order system to prevent database meltdown.
 */
@Component
public class QueueScheduler {

    private static final Logger log = LoggerFactory.getLogger(QueueScheduler.class);
    private final QueueManager queueManager;

    // Hardcoded for Phase 4. In production, this would be fetched from DB/Redis dynamically per product.
    private static final Long ACTIVE_PRODUCT_ID = 1001L; 
    
    // Number of users to let through per second based on downstream capacity
    private static final int BATCH_SIZE = 500; 

    public QueueScheduler(QueueManager queueManager) {
        this.queueManager = queueManager;
    }

    /**
     * Runs every 1 second to promote users from WAITING to ALLOWED.
     * ZPOPMIN ensures thread safety even if deployed across multiple Kubernetes pods.
     */
    @Scheduled(fixedRate = 1000)
    public void processQueue() {
        try {
            // 1. Atomically take the next batch of users
            Set<Long> usersToPromote = queueManager.popNextBatch(ACTIVE_PRODUCT_ID, BATCH_SIZE);

            // 2. Grant them access
            if (!usersToPromote.isEmpty()) {
                queueManager.allowUsers(ACTIVE_PRODUCT_ID, usersToPromote);
                log.info("Promoted {} users for Product {}. Target batch size: {}", 
                        usersToPromote.size(), ACTIVE_PRODUCT_ID, BATCH_SIZE);
            }
        } catch (Exception e) {
            log.error("Error processing queue for product {}", ACTIVE_PRODUCT_ID, e);
        }
    }
}