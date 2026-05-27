// server/src/main/java/com/flashsale/inventory/InventoryManager.java

package com.flashsale.inventory;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Orchestrates the caching layers for inventory.
 * Utilizes a JVM-level memory cache to prevent Redis bottlenecks when items sell out.
 */
@Component
public class InventoryManager {

    private final RedisInventoryService redisInventoryService;
    
    // Memory flag to instantly reject requests if stock is 0 (stops network calls to Redis)
    private final Map<Long, Boolean> localSoldOutMap = new ConcurrentHashMap<>();

    public InventoryManager(RedisInventoryService redisInventoryService) {
        this.redisInventoryService = redisInventoryService;
    }

    /**
     * Attempts to reserve stock using a two-tier check (JVM -> Redis).
     */
    public boolean reserveStock(Long productId) {
        // 1. JVM Memory Check (O(1) local check)
        if (Boolean.TRUE.equals(localSoldOutMap.get(productId))) {
            return false; 
        }

        // 2. Redis Atomic Deduction
        boolean success = redisInventoryService.deductStock(productId);

        if (!success) {
            // Mark as sold out in JVM memory so subsequent requests fail instantly
            localSoldOutMap.put(productId, true);
        }

        return success;
    }

    /**
     * Pre-warms the cache and Redis before the flash sale begins.
     */
    public void loadInventoryToCache(Long productId, int stock) {
        redisInventoryService.initStock(productId, stock);
        localSoldOutMap.put(productId, false);
    }
    
    /**
     * Rolls back stock and resets the JVM flag if an order is cancelled.
     */
    public void rollbackStock(Long productId) {
        redisInventoryService.restoreStock(productId);
        // Ensure JVM flag allows requests again
        localSoldOutMap.put(productId, false);
    }
}