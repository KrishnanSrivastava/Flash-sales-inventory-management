// server/src/main/java/com/flashsale/order/OrderStateMachine.java

package com.flashsale.order;

import com.flashsale.entity.Order.OrderStatus;
import org.springframework.stereotype.Component;

/**
 * Strict state machine to prevent illegal order transitions.
 * Prevents race conditions where a cancelled order might accidentally be marked as paid.
 */
@Component
public class OrderStateMachine {

    /**
     * Evaluates if transitioning from the current state to the next state is legal.
     */
    public boolean canTransition(OrderStatus current, OrderStatus next) {
        if (current == null || next == null) return false;

        return switch (current) {
            case CREATED -> next == OrderStatus.RESERVED || next == OrderStatus.FAILED;
            case RESERVED -> next == OrderStatus.PAID || next == OrderStatus.CANCELLED || next == OrderStatus.FAILED;
            // Terminal states cannot transition anywhere else
            case PAID, FAILED, CANCELLED -> false;
        };
    }
}