package com.test.mini.payments.repository;

import com.test.mini.payments.entity.Payment;
import com.test.mini.payments.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment,String> {
    Optional<Payment> findByOrderIdAndStatus(String orderId, PaymentStatus status);
}
