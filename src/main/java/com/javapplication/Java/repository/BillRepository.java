package com.javapplication.Java.repository;

import com.javapplication.Java.entity.Bill;
import com.javapplication.Java.enums.BillStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** JPA access for postpaid bills and billing queries. */
public interface BillRepository extends JpaRepository<Bill, Long> {
    Optional<Bill> findByBillReference(String billReference);
    List<Bill> findByCustomerId(Long customerId);
    List<Bill> findByStatus(BillStatus status);
    boolean existsByReadingId(Long readingId);
}
