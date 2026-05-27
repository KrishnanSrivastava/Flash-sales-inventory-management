// server/src/main/java/com/flashsale/service/NotificationService.java

package com.flashsale.service;

import com.flashsale.entity.Order;
import com.flashsale.notification.EmailService;
import com.flashsale.notification.SmsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Orchestrator for system-wide communications.
 * Can be called directly by the OrderService or PaymentService, 
 * or triggered via Spring ApplicationEvents.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final EmailService emailService;
    private final SmsService smsService;

    public NotificationService(EmailService emailService, SmsService smsService) {
        this.emailService = emailService;
        this.smsService = smsService;
    }

    /**
     * Evaluates the new state of an order and routes notifications accordingly.
     * Fast-returns immediately while underlying services process the I/O.
     */
    public void notifyOrderStatusChange(Order order) {
        if (order == null || order.getStatus() == null) {
            return;
        }

        Long userId = order.getUserId();
        Long orderId = order.getId();

        switch (order.getStatus()) {
            case PAID -> {
                log.debug("Triggering success notifications for Order {}", orderId);
                emailService.sendOrderConfirmation(userId, orderId);
                smsService.sendSmsAlert(userId, "Success! Your flash sale order #" + orderId + " is confirmed.");
            }
            case FAILED -> {
                log.debug("Triggering failure notifications for Order {}", orderId);
                emailService.sendPaymentFailure(userId, orderId);
                smsService.sendSmsAlert(userId, "Payment failed for order #" + orderId + ". Please try again.");
            }
            case CANCELLED -> {
                log.debug("Triggering cancellation notifications for Order {}", orderId);
                smsService.sendSmsAlert(userId, "Your order #" + orderId + " has been cancelled due to inactivity.");
            }
            default -> {
                // Ignore transient states like CREATED and RESERVED to prevent spam
            }
        }
    }
}