// server/src/main/java/com/flashsale/payment/PaymentWebhookHandler.java

package com.flashsale.payment;

import com.flashsale.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;

/**
 * Safely processes incoming webhooks.
 * Webhooks can be retried by the provider, so processing must be strictly idempotent.
 */
@Component
public class PaymentWebhookHandler {

    private static final Logger log = LoggerFactory.getLogger(PaymentWebhookHandler.class);
    private final PaymentGateway paymentGateway;
    private final PaymentService paymentService;
    private final StringRedisTemplate redisTemplate;

    public PaymentWebhookHandler(PaymentGateway paymentGateway, 
                                 PaymentService paymentService, 
                                 StringRedisTemplate redisTemplate) {
        this.paymentGateway = paymentGateway;
        this.paymentService = paymentService;
        this.redisTemplate = redisTemplate;
    }

    public void handleIncomingWebhook(String payload, String signature) {
        // 1. Verify cryptographic signature
        if (!paymentGateway.verifyWebhookSignature(payload, signature)) {
            throw new SecurityException("Invalid webhook signature");
        }

        // 2. Parse payload
        Map<String, Object> eventData = paymentGateway.parseWebhook(payload);
        String eventType = (String) eventData.get("event");
        String transactionId = (String) eventData.get("transactionId");
        Long orderId = (Long) eventData.get("orderId");

        // 3. Idempotency Check via Redis (Distributed Lock)
        String idempotencyKey = "webhook:processed:" + transactionId;
        Boolean isNewEvent = redisTemplate.opsForValue().setIfAbsent(idempotencyKey, "DONE", Duration.ofDays(1));

        if (Boolean.FALSE.equals(isNewEvent)) {
            log.info("Duplicate webhook received for transaction {}. Ignoring.", transactionId);
            return; 
        }

        // 4. Process Business Logic
        if ("payment.captured".equals(eventType)) {
            paymentService.processPaymentSuccess(orderId, transactionId);
        } else if ("payment.failed".equals(eventType)) {
            log.warn("Payment failed for Order {}", orderId);
            // Handle failure logic...
        }
    }
}