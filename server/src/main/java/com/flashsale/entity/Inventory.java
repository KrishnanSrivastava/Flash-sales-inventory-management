// server/src/main/java/com/flashsale/entity/Inventory.java

package com.flashsale.entity;

import jakarta.persistence.*;

/**
 * Database entity for product inventory.
 * Used for long-term persistence and reconciliation, while Redis handles the live flash sale.
 */
@Entity
@Table(name = "inventory")
public class Inventory {

    @Id
    @Column(name = "product_id")
    private Long productId;

    @Column(name = "total_stock", nullable = false)
    private Integer totalStock;

    @Column(name = "available_stock", nullable = false)
    private Integer availableStock;

    // Optimistic locking to prevent dirty writes during background DB syncs
    @Version
    private Long version;

    public Inventory() {}

    public Inventory(Long productId, Integer totalStock, Integer availableStock) {
        this.productId = productId;
        this.totalStock = totalStock;
        this.availableStock = availableStock;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getTotalStock() {
        return totalStock;
    }

    public void setTotalStock(Integer totalStock) {
        this.totalStock = totalStock;
    }

    public Integer getAvailableStock() {
        return availableStock;
    }

    public void setAvailableStock(Integer availableStock) {
        this.availableStock = availableStock;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}