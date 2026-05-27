// server/src/main/java/com/flashsale/bot/RateLimiter.java

package com.flashsale.bot;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Redis-based fixed-window rate limiter.
 * Utilizes atomic INCR and EXPIRE for extreme performance under 100k+ concurrent users.
 */
@Component
public class RateLimiter {

    private final StringRedisTemplate redisTemplate;
    
    // Allow 50 requests per minute per fingerprint
    private static final int MAX_REQUESTS_PER_MINUTE = 50;
    private static final Duration WINDOW_DURATION = Duration.ofMinutes(1);

    public RateLimiter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Increments the request count and checks if the limit is exceeded.
     * @return true if allowed, false if rate limited.
     */
    public boolean isAllowed(String fingerprint) {
        String key = "ratelimit:fp:" + fingerprint;
        
        Long currentRequests = redisTemplate.opsForValue().increment(key);
        
        // If it's the first request in the window, set the expiry
        if (currentRequests != null && currentRequests == 1L) {
            redisTemplate.expire(key, WINDOW_DURATION);
        }
        
        return currentRequests != null && currentRequests <= MAX_REQUESTS_PER_MINUTE;
    }

    /**
     * Get current request count for risk scoring.
     */
    public int getCurrentRequestCount(String fingerprint) {
        String key = "ratelimit:fp:" + fingerprint;
        String val = redisTemplate.opsForValue().get(key);
        return val != null ? Integer.parseInt(val) : 0;
    }
    
    public int getMaxRequests() {
        return MAX_REQUESTS_PER_MINUTE;
    }
}