// server/src/main/java/com/flashsale/bot/FingerprintService.java

package com.flashsale.bot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * Generates a unique client fingerprint to identify anonymous traffic.
 * Helps prevent bots from bypassing IP rate limits by rotating IPs but keeping the same device signature.
 */
@Service
public class FingerprintService {

    private static final Logger log = LoggerFactory.getLogger(FingerprintService.class);

    /**
     * Generates a SHA-256 hash of the client's core attributes.
     */
    public String generateFingerprint(String ipAddress, String userAgent) {
        try {
            String rawFingerprint = String.format("%s|%s", ipAddress, userAgent != null ? userAgent : "UNKNOWN");
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawFingerprint.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            log.error("SHA-256 algorithm not found", e);
            // Fallback to a simpler hash if algorithm fails (should never happen in standard JVM)
            return String.valueOf((ipAddress + userAgent).hashCode());
        }
    }
}