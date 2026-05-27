// server/src/main/java/com/flashsale/config/JwtConfig.java

package com.flashsale.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * JWT Configuration properties mapped from application.yml
 */
@Configuration
@ConfigurationProperties(prefix = "app.jwt")
public class JwtConfig {
    
    // Default values fallback (should be overridden by environment variables in prod)
    private String secret = "flashSaleSuperSecretKeyThatShouldBeStoredInVaultAndNotHere";
    private long expirationMs = 86400000; // 24 hours by default

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    public void setExpirationMs(long expirationMs) {
        this.expirationMs = expirationMs;
    }
}