// server/src/main/java/com/flashsale/notification/SmsService.java

package com.flashsale.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Handles asynchronous SMS dispatch.
 * In production, this would integrate with an API like Twilio or AWS SNS.
 */
@Service
public class SmsService {

    private static final Logger log = LoggerFactory.getLogger(SmsService.class);

    /**
     * Sends an immediate SMS alert in a non-blocking thread.
     */
    @Async
    public void sendSmsAlert(Long userId, String message) {
        try {
            // Simulating network latency to an SMS Gateway
            Thread.sleep(50);
            log.info("[SMS] Message sent to User {}: {}", userId, message);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("SMS dispatch interrupted for User {}", userId, e);
        }
    }
}