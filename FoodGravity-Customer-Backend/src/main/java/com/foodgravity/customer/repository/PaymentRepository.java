package com.foodgravity.customer.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.foodgravity.customer.entity.Payment;
import com.foodgravity.customer.entity.PaymentStatus;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByOrderIdOrderByCreatedAtDesc(Long orderId);

    Optional<Payment> findByTransactionId(String transactionId);
    
    Optional<Payment> findFirstByOrderIdAndPaymentStatusOrderByCreatedAtDesc(
            Long orderId,
            PaymentStatus paymentStatus
    );

}