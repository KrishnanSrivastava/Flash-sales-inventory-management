// server/src/main/java/com/flashsale/payment/RazorpayService.java

package com.flashsale.payment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * Mock implementation of the Razorpay integration.
 * In production, this would use the official Razorpay Java SDK.
 */
@Service
public class RazorpayService implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(RazorpayService.class);
    private static final String PROVIDER_NAME = "RAZORPAY";

    @Override
    public String createPaymentIntent(Long orderId, BigDecimal amount) {
        // Mocking an API call to Razorpay
        String mockOrderId = "order_" + UUID.randomUUID().toString().substring(0, 10);
        log.info("Created Razorpay intent {} for internal Order {}", mockOrderId, orderId);
        return mockOrderId;
    }

    @Override
    public boolean verifyWebhookSignature(String payload, String signature) {
        // Mock signature verification (e.g., using HmacSHA256 in real life)
        return signature != null && !signature.isEmpty();
    }

    @Override
    public Map<String, Object> parseWebhook(String payload) {
        // Mock parsing logic
        // In reality, you'd parse JSON and extract event type and payload entities
        return Map.of(
                "event", "payment.captured",
                "orderId", 1L, // Mock parsed internal ID
                "transactionId", "pay_" + UUID.randomUUID().toString().substring(0, 10),
                "status", "captured"
        );
    }
    
    public String getProviderName() {
        return PROVIDER_NAME;
    }
}