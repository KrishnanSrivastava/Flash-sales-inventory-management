// server/src/main/java/com/flashsale/controller/PaymentController.java

package com.flashsale.controller;

import com.flashsale.dto.PaymentRequest;
import com.flashsale.payment.PaymentWebhookHandler;
import com.flashsale.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller for handling payment initiation and provider webhooks.
 */
@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentWebhookHandler webhookHandler;

    public PaymentController(PaymentService paymentService, PaymentWebhookHandler webhookHandler) {
        this.paymentService = paymentService;
        this.webhookHandler = webhookHandler;
    }

    /**
     * Called by the React frontend to initialize the payment flow.
     */
    @PostMapping("/initiate")
    public ResponseEntity<?> initiatePayment(@Valid @RequestBody PaymentRequest request,
                                             @AuthenticationPrincipal Long userId) {
        try {
            Map<String, String> paymentData = paymentService.initiatePayment(request, userId);
            return ResponseEntity.ok(Map.of("success", true, "data", paymentData));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    /**
     * Webhook endpoint called by the third-party provider (e.g., Razorpay/Stripe).
     * Bypasses Spring Security (configured in WebSecurityConfig phase 1).
     */
    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(@RequestBody String payload,
                                                @RequestHeader("X-Razorpay-Signature") String signature) {
        try {
            webhookHandler.handleIncomingWebhook(payload, signature);
            // Always return 200 OK immediately to the provider so they stop retrying
            return ResponseEntity.ok("OK");
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Signature");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Webhook Error");
        }
    }
}