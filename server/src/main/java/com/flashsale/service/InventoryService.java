// server/src/main/java/com/flashsale/service/InventoryService.java

package com.flashsale.service;

import com.flashsale.inventory.InventoryManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Business service layer handling high-level inventory operations.
 */
@Service
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);
    private final InventoryManager inventoryManager;

    public InventoryService(InventoryManager inventoryManager) {
        this.inventoryManager = inventoryManager;
    }

    /**
     * Core business method to lock inventory for a user.
     * Called by the OrderService during checkout.
     */
    public boolean lockInventory(Long productId) {
        boolean reserved = inventoryManager.reserveStock(productId);
        if (reserved) {
            log.info("Successfully locked inventory for product {}", productId);
        } else {
            log.warn("Failed to lock inventory for product {} - Sold Out", productId);
        }
        return reserved;
    }

    /**
     * Frees inventory if the user's checkout session times out or fails.
     */
    public void releaseInventory(Long productId) {
        inventoryManager.rollbackStock(productId);
        log.info("Released inventory lock for product {}", productId);
    }
}