// server/src/main/java/com/flashsale/service/PaymentService.java

package com.flashsale.service;

import com.flashsale.dto.PaymentRequest;
import com.flashsale.entity.Order;
import com.flashsale.entity.Payment;
import com.flashsale.payment.PaymentGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Orchestrates payment creation and status updates.
 */
@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentGateway paymentGateway;
    private final OrderService orderService; // To trigger state transitions
    
    // Note: PaymentRepository will be added in Phase 10

    public PaymentService(PaymentGateway paymentGateway, OrderService orderService) {
        this.paymentGateway = paymentGateway;
        this.orderService = orderService;
    }

    /**
     * Generates the client secret / token required for the frontend to open the payment modal.
     */
    public Map<String, String> initiatePayment(PaymentRequest request, Long userId) {
        // 1. Fetch Order (Mocked for now)
        Order order = new Order();
        order.setId(request.getOrderId());
        order.setAmount(new BigDecimal("99.99"));
        order.setStatus(Order.OrderStatus.RESERVED);

        // 2. Validate Order state
        if (order.getStatus() != Order.OrderStatus.RESERVED) {
            throw new IllegalStateException("Order is not in a valid state for payment.");
        }

        // 3. Create Gateway Intent
        String transactionId = paymentGateway.createPaymentIntent(order.getId(), order.getAmount());

        // 4. Create local Payment record
        Payment payment = new Payment();
        payment.setOrderId(order.getId());
        payment.setTransactionId(transactionId);
        payment.setProvider("RAZORPAY");
        payment.setAmount(order.getAmount());
        payment.setStatus(Payment.PaymentStatus.PENDING);
        // paymentRepository.save(payment);

        return Map.of(
                "transactionId", transactionId,
                "amount", order.getAmount().toString(),
                "currency", "USD"
        );
    }

    /**
     * Processes verified webhook data to finalize the order.
     */
    public void processPaymentSuccess(Long orderId, String transactionId) {
        // Mock order retrieval
        Order order = new Order();
        order.setId(orderId);
        order.setStatus(Order.OrderStatus.RESERVED);

        // 1. Update Order State
        try {
            orderService.transitionState(order, Order.OrderStatus.PAID);
            log.info("Order {} successfully PAID via transaction {}", orderId, transactionId);
            // orderRepository.save(order);
            
            // 2. Update Payment State
            // Payment payment = paymentRepository.findByOrderId(orderId);
            // payment.setStatus(Payment.PaymentStatus.SUCCESS);
            // paymentRepository.save(payment);
            
        } catch (IllegalStateException e) {
            log.warn("Webhook attempt on already processed Order {}: {}", orderId, e.getMessage());
        }
    }
}