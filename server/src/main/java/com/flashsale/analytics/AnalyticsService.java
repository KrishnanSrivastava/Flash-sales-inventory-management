// server/src/main/java/com/flashsale/analytics/AnalyticsService.java

package com.flashsale.analytics;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Service to aggregate and retrieve real-time flash sale metrics.
 * Designed to power an admin dashboard.
 */
@Service
public class AnalyticsService {

    private final StringRedisTemplate redisTemplate;

    private static final String METRICS_HASH_PREFIX = "flashsale:analytics:counters:";
    private static final String UNIQUE_USERS_HLL_PREFIX = "flashsale:analytics:unique_users:";

    public AnalyticsService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Fetches a real-time snapshot of the current day's flash sale performance.
     */
    public Map<String, Object> getRealTimeDashboardMetrics(Long productId) {
        String date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        String countersKey = METRICS_HASH_PREFIX + date;
        String hllKey = UNIQUE_USERS_HLL_PREFIX + productId + ":" + date;

        Map<String, Object> metrics = new HashMap<>();

        // 1. Get raw counters from Redis Hash
        Map<Object, Object> rawCounters = redisTemplate.opsForHash().entries(countersKey);
        
        // 2. Get unique user estimate from HyperLogLog
        Long uniqueUsers = redisTemplate.opsForHyperLogLog().size(hllKey);
        
        metrics.put("unique_queue_participants", uniqueUsers != null ? uniqueUsers : 0);
        metrics.put("total_queue_joins", parseCounter(rawCounters.get("queue_joins:product:" + productId)));
        metrics.put("orders_created", parseCounter(rawCounters.get("orders_created:product:" + productId)));
        metrics.put("payments_successful", parseCounter(rawCounters.get("payments_success")));
        metrics.put("payments_failed", parseCounter(rawCounters.get("payments_failed")));

        // Calculate a basic conversion rate
        long unique = (Long) metrics.get("unique_queue_participants");
        long orders = (Long) metrics.get("orders_created");
        double conversionRate = unique > 0 ? ((double) orders / unique) * 100 : 0.0;
        
        metrics.put("conversion_rate_percentage", String.format("%.2f", conversionRate));

        return metrics;
    }

    private long parseCounter(Object value) {
        if (value == null) return 0L;
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}