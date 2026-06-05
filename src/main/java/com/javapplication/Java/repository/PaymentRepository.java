package com.javapplication.Java.repository;

import com.javapplication.Java.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** JPA access for bill payment records. */
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByBillId(Long billId);
    List<Payment> findByBillCustomerId(Long customerId);
}
