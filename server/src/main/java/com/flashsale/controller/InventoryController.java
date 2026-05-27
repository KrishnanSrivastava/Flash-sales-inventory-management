// server/src/main/java/com/flashsale/controller/InventoryController.java

package com.flashsale.controller;

import com.flashsale.inventory.InventoryManager;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller for managing inventory.
 * Note: Checkouts happen via OrderController. This is primarily for Admin setup.
 */
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryManager inventoryManager;

    public InventoryController(InventoryManager inventoryManager) {
        this.inventoryManager = inventoryManager;
    }

    /**
     * Admin endpoint to load database stock into Redis right before a sale.
     * Protected by method-level security (requires ADMIN role).
     */
    @PostMapping("/{productId}/init")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> initializeInventory(@PathVariable Long productId, 
                                                 @RequestParam int stock) {
        
        inventoryManager.loadInventoryToCache(productId, stock);
        
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Inventory loaded to Redis successfully",
                "productId", productId,
                "stock", stock
        ));
    }
}