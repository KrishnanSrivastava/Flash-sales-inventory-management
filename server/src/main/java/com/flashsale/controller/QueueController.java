// server/src/main/java/com/flashsale/controller/QueueController.java

package com.flashsale.controller;

import com.flashsale.queue.QueueService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * API endpoints for frontend queue interactions.
 * Secured by JWT; protected by BotFilter (from Phase 1 & 3).
 */
@RestController
@RequestMapping("/api/queue")
public class QueueController {

    private final QueueService queueService;

    public QueueController(QueueService queueService) {
        this.queueService = queueService;
    }

    /**
     * Endpoint to join the queue. 
     * Requires valid JWT (userId extracted automatically by Spring Security).
     */
    @PostMapping("/{productId}/join")
    public ResponseEntity<?> joinQueue(@PathVariable Long productId, 
                                       @AuthenticationPrincipal Long userId) {
        
        boolean joined = queueService.joinQueue(productId, userId);
        
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", joined ? "Successfully joined queue" : "Already in queue or allowed"
        ));
    }

    /**
     * High-frequency polling endpoint used by the React frontend.
     * Highly optimized: hits Redis $O(\log N)$ ZRANK without touching the database.
     */
    @GetMapping("/{productId}/status")
    public ResponseEntity<?> getQueueStatus(@PathVariable Long productId, 
                                            @AuthenticationPrincipal Long userId) {
        
        Map<String, Object> status = queueService.getStatus(productId, userId);
        return ResponseEntity.ok(status);
    }
}