// server/src/main/java/com/flashsale/repository/OrderRepository.java

package com.flashsale.repository;

import com.flashsale.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Used to verify if an order was already processed in the event of a Redis cache miss.
     */
    Optional<Order> findByIdempotencyKey(String idempotencyKey);

    /**
     * Used for the user's order history dashboard.
     */
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
}