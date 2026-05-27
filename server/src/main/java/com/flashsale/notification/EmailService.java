// server/src/main/java/com/flashsale/notification/EmailService.java

package com.flashsale.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Handles asynchronous email dispatch.
 * In production, this would integrate with Amazon SES, SendGrid, or Spring Mail.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    /**
     * Executes in a separate thread pool to prevent blocking the checkout flow.
     */
    @Async
    public void sendOrderConfirmation(Long userId, Long orderId) {
        try {
            // Simulating network latency to a third-party SMTP server
            Thread.sleep(100);
            log.info("[EMAIL] Order confirmation securely dispatched to User {} for Order {}", userId, orderId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Email dispatch interrupted for Order {}", orderId, e);
        }
    }

    @Async
    public void sendPaymentFailure(Long userId, Long orderId) {
        try {
            Thread.sleep(100);
            log.info("[EMAIL] Payment failure notice dispatched to User {} for Order {}", userId, orderId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Email dispatch interrupted for Order {}", orderId, e);
        }
    }
}