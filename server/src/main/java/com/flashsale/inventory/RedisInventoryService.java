// server/src/main/java/com/flashsale/inventory/RedisInventoryService.java

package com.flashsale.inventory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class RedisInventoryService {

    private static final Logger logger = LoggerFactory.getLogger(RedisInventoryService.class);
    private static final String STOCK_KEY_PREFIX = "flashsale:stock:";
    
    private final StringRedisTemplate redisTemplate;
    private final RedisScript<Long> deductStockScript;

    public RedisInventoryService(StringRedisTemplate redisTemplate, RedisScript<Long> deductStockScript) {
        this.redisTemplate = redisTemplate;
        this.deductStockScript = deductStockScript; // FIX: Was "ductStockScript"
    }

    public boolean deductStock(Long productId) {
        String key = STOCK_KEY_PREFIX + productId;
        
        Long result = redisTemplate.execute(deductStockScript, Collections.singletonList(key), "1");

        if (result != null && result >= 0L) {
            return true;
        } else {
            logger.warn("Redis deduction failed for product {}", productId);
            return false;
        }
    }

    public void initStock(Long productId, int stock) {
        redisTemplate.opsForValue().set(STOCK_KEY_PREFIX + productId, String.valueOf(stock));
    }
    
    public void restoreStock(Long productId) {
        redisTemplate.opsForValue().increment(STOCK_KEY_PREFIX + productId);
    }
}