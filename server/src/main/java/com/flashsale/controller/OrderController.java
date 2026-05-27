// server/src/main/java/com/flashsale/controller/OrderController.java

package com.flashsale.controller;

import com.flashsale.dto.OrderRequest;
import com.flashsale.entity.Order;
import com.flashsale.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Protected endpoint for checkout/order creation.
 */
@RestController
@RequestMapping("/api/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Initiates the checkout process.
     * Expects a valid JWT from which it extracts the userId.
     */
    @PostMapping("/create")
    public ResponseEntity<?> createOrder(@Valid @RequestBody OrderRequest request,
                                         @AuthenticationPrincipal Long userId) {
        try {
            Order order = orderService.createOrder(request, userId);
            
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "orderId", order.getId() != null ? order.getId() : "MOCK_ID_123", // Replaced by real ID in Phase 10
                    "status", order.getStatus()
            ));

        } catch (IllegalStateException e) {
            // Catches Idempotency violations and invalid state shifts
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "success", false,
                    "error", e.getMessage()
            ));
        } catch (SecurityException e) {
            // Catches queue bypass attempts
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "success", false,
                    "error", e.getMessage()
            ));
        } catch (RuntimeException e) {
            // Catches out-of-stock scenarios
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "success", false,
                    "error", e.getMessage()
            ));
        }
    }
}