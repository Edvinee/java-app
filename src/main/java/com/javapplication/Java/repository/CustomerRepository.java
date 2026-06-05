package com.javapplication.Java.repository;

import com.javapplication.Java.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** JPA access for registered utility customers. */
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByNationalId(String nationalId);
    boolean existsByEmail(String email);
    Optional<Customer> findByNationalId(String nationalId);
}
