// server/src/main/java/com/flashsale/order/OrderManager.java

package com.flashsale.order;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Handles fast, pre-database checks like Idempotency via Redis.
 */
@Component
public class OrderManager {

    private final StringRedisTemplate redisTemplate;
    
    // Idempotency keys expire after 24 hours to clear Redis memory
    private static final Duration IDEMPOTENCY_TTL = Duration.ofHours(24);

    public OrderManager(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Distributed lock / Idempotency check.
     * Uses atomic SETNX (setIfAbsent) to ensure a request payload is processed exactly once.
     */
    public boolean checkAndSetIdempotency(String idempotencyKey) {
        String key = "flashsale:idempotency:" + idempotencyKey;
        Boolean isNewRequest = redisTemplate.opsForValue().setIfAbsent(key, "PROCESSING", IDEMPOTENCY_TTL);
        return Boolean.TRUE.equals(isNewRequest);
    }
}