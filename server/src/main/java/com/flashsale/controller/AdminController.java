// server/src/main/java/com/flashsale/controller/AdminController.java

package com.flashsale.controller;

import com.flashsale.analytics.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Protected controller for Admin operations.
 * Hooks up the AnalyticsService to provide real-time dashboard metrics for the frontend.
 */
@RestController
@RequestMapping("/api/admin")
// This annotation ensures ONLY users with the ADMIN role in their JWT can access this controller
@PreAuthorize("hasRole('ADMIN')") 
public class AdminController {

    private final AnalyticsService analyticsService;

    public AdminController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    /**
     * Exposes the real-time metrics for the flash sale dashboard.
     * Evaluates unique queue joins, active orders, and conversion rates.
     */
    @GetMapping("/analytics/{productId}")
    public ResponseEntity<?> getDashboardMetrics(@PathVariable Long productId) {
        
        // Fetch the metrics from the Redis-backed AnalyticsService you already wrote
        Map<String, Object> metrics = analyticsService.getRealTimeDashboardMetrics(productId);
        
        // Wrap it in a standardized JSON response for your React frontend
        return ResponseEntity.ok(Map.of(
                "success", true,
                "productId", productId,
                "metrics", metrics
        ));
    }
}