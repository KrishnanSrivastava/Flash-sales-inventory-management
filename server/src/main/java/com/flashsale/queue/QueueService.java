// server/src/main/java/com/flashsale/queue/QueueService.java

package com.flashsale.queue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Business logic layer for queue management.
 */
@Service
public class QueueService {

    private static final Logger log = LoggerFactory.getLogger(QueueService.class);
    private final QueueManager queueManager;

    public QueueService(QueueManager queueManager) {
        this.queueManager = queueManager;
    }

    /**
     * Handles a user's request to join the flash sale queue.
     */
    public boolean joinQueue(Long productId, Long userId) {
        // Fast fail: check if they are already allowed
        if (queueManager.isAllowed(productId, userId)) {
            return true;
        }

        boolean enqueued = queueManager.enqueue(productId, userId);
        if (enqueued) {
            log.info("User {} joined queue for Product {}", userId, productId);
        }
        return enqueued;
    }

    /**
     * Polled by the frontend to determine what UI to show the user.
     */
    public Map<String, Object> getStatus(Long productId, Long userId) {
        // 1. Check if they have been granted access
        if (queueManager.isAllowed(productId, userId)) {
            return Map.of("status", "ALLOWED");
        }

        // 2. If not allowed, check their position in the waiting line
        Long rank = queueManager.getQueueRank(productId, userId);
        if (rank != null) {
            // Rank is 0-indexed, so add 1 for human-readable position
            return Map.of(
                    "status", "WAITING",
                    "position", rank + 1
            );
        }

        // 3. Not in queue at all
        return Map.of("status", "NOT_IN_QUEUE");
    }
}