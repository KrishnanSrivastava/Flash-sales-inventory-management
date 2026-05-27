// server/src/main/java/com/flashsale/dto/OrderRequest.java

package com.flashsale.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Payload for checkout requests.
 */
public class OrderRequest {

    @NotNull(message = "Product ID is required")
    private Long productId;

    @NotBlank(message = "Idempotency key is required to prevent duplicate orders")
    private String idempotencyKey;

    public OrderRequest() {}

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }
}