// server/src/main/java/com/flashsale/analytics/EventLogger.java

package com.flashsale.analytics;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * High-throughput asynchronous event logger.
 * Utilizes Redis atomic increments and HyperLogLog for $O(1)$ metric aggregations.
 */
@Component
public class EventLogger {

    private static final Logger log = LoggerFactory.getLogger(EventLogger.class);
    private final StringRedisTemplate redisTemplate;

    // Keys mapped by date to allow for historical rollups
    private static final String METRICS_HASH_PREFIX = "flashsale:analytics:counters:";
    private static final String UNIQUE_USERS_HLL_PREFIX = "flashsale:analytics:unique_users:";

    public EventLogger(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private String getTodayDateString() {
        return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    /**
     * Tracks unique users joining the queue using HyperLogLog (minimal memory usage).
     * Also increments the total queue join counter.
     */
    @Async
    public void logQueueJoin(Long productId, Long userId) {
        try {
            String date = getTodayDateString();
            String hllKey = UNIQUE_USERS_HLL_PREFIX + productId + ":" + date;
            String countersKey = METRICS_HASH_PREFIX + date;

            // Add user to HyperLogLog to estimate unique participants
            redisTemplate.opsForHyperLogLog().add(hllKey, String.valueOf(userId));
            
            // Increment total queue joins (allows us to see total vs unique)
            redisTemplate.opsForHash().increment(countersKey, "queue_joins:product:" + productId, 1);
        } catch (Exception e) {
            log.error("Failed to log queue join event", e);
        }
    }

    /**
     * Atomically increments the counter for created orders.
     */
    @Async
    public void logOrderCreated(Long productId) {
        try {
            String countersKey = METRICS_HASH_PREFIX + getTodayDateString();
            redisTemplate.opsForHash().increment(countersKey, "orders_created:product:" + productId, 1);
        } catch (Exception e) {
            log.error("Failed to log order created event", e);
        }
    }

    /**
     * Tracks payment successes and failures to monitor gateway health.
     */
    @Async
    public void logPaymentEvent(String status) {
        try {
            String countersKey = METRICS_HASH_PREFIX + getTodayDateString();
            redisTemplate.opsForHash().increment(countersKey, "payments_" + status.toLowerCase(), 1);
        } catch (Exception e) {
            log.error("Failed to log payment event", e);
        }
    }
}