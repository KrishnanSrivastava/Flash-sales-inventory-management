// server/src/main/java/com/flashsale/payment/PaymentGateway.java

package com.flashsale.payment;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Abstraction layer for payment providers.
 * Allows easy swapping between Razorpay, Stripe, or PayPal without changing core logic.
 */
public interface PaymentGateway {
    
    /**
     * Initializes a transaction with the third-party provider.
     */
    String createPaymentIntent(Long orderId, BigDecimal amount);

    /**
     * Cryptographically verifies the incoming webhook to ensure it actually came from the provider.
     */
    boolean verifyWebhookSignature(String payload, String signature);
    
    /**
     * Parses the provider-specific webhook payload into a standardized map.
     */
    Map<String, Object> parseWebhook(String payload);
}