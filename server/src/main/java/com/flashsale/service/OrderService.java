// server/src/main/java/com/flashsale/service/OrderService.java

package com.flashsale.service;

import com.flashsale.dto.OrderRequest;
import com.flashsale.entity.Order;
import com.flashsale.order.OrderManager;
import com.flashsale.order.OrderStateMachine;
import com.flashsale.queue.QueueManager;
import com.flashsale.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderManager orderManager;
    private final OrderStateMachine stateMachine;
    private final QueueManager queueManager;
    private final InventoryService inventoryService;
    private final OrderRepository orderRepository;

    public OrderService(OrderManager orderManager, OrderStateMachine stateMachine, 
                        QueueManager queueManager, InventoryService inventoryService, 
                        OrderRepository orderRepository) {
        this.orderManager = orderManager;
        this.stateMachine = stateMachine;
        this.queueManager = queueManager;
        this.inventoryService = inventoryService;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Order createOrder(OrderRequest request, Long userId) {
        if (!orderManager.checkAndSetIdempotency(request.getIdempotencyKey())) {
            return orderRepository.findByIdempotencyKey(request.getIdempotencyKey())
                    .orElseThrow(() -> new IllegalStateException("Order processing."));
        }

        if (!queueManager.isAllowed(request.getProductId(), userId)) {
            throw new SecurityException("User has not been granted queue access.");
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setProductId(request.getProductId());
        order.setAmount(new BigDecimal("99.99")); 
        order.setIdempotencyKey(request.getIdempotencyKey());
        order.setStatus(Order.OrderStatus.CREATED);
        
        // Save CREATED state to DB
        order = orderRepository.save(order);

        boolean stockLocked = inventoryService.lockInventory(request.getProductId());

        if (stockLocked) {
            transitionState(order, Order.OrderStatus.RESERVED);
            order = orderRepository.save(order); // Save RESERVED state
        } else {
            transitionState(order, Order.OrderStatus.FAILED);
            orderRepository.save(order);
            throw new RuntimeException("Product is out of stock.");
        }

        return order;
    }

    public void transitionState(Order order, Order.OrderStatus nextState) {
        if (!stateMachine.canTransition(order.getStatus(), nextState)) {
            throw new IllegalStateException("Invalid order state transition");
        }
        order.setStatus(nextState);
    }
}