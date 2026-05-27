// server/src/main/java/com/flashsale/repository/PaymentRepository.java

package com.flashsale.repository;

import com.flashsale.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * Used to find the payment record when an order needs to be updated.
     */
    Optional<Payment> findByOrderId(Long orderId);

    /**
     * Used by the Webhook Handler (Phase 7) to find a payment by the gateway's ID.
     */
    Optional<Payment> findByTransactionId(String transactionId);
}