// server/src/main/java/com/flashsale/inventory/StockLuaScript.java

package com.flashsale.inventory;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.DefaultRedisScript;

/**
 * Configuration to load the Lua script into the Spring context.
 * The script is loaded once at startup and cached by Redis for blazing fast execution.
 */
@Configuration
public class StockLuaScript {

    @Bean
    public DefaultRedisScript<Long> deductStockScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        // The actual Lua script will be created in Phase 13
        script.setLocation(new ClassPathResource("scripts/deduct-stock.lua"));
        // Returns 1 (success), 0 (sold out), or -1 (product not found)
        script.setResultType(Long.class);
        return script;
    }
}