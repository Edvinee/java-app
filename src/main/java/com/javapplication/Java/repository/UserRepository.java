package com.javapplication.Java.repository;

import com.javapplication.Java.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** JPA access for system users including email lookup. */
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByCustomerId(Long customerId);
}
