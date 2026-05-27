// server/src/main/java/com/flashsale/dto/PaymentRequest.java

package com.flashsale.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Payload for initiating a payment intent from the frontend.
 */
public class PaymentRequest {

    @NotNull(message = "Order ID is required")
    private Long orderId;

    public PaymentRequest() {}

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
}