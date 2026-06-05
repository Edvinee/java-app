package com.javapplication.Java.repository;

import com.javapplication.Java.entity.PrepaidAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Repository for prepaid meter balances. */
public interface PrepaidAccountRepository extends JpaRepository<PrepaidAccount, Long> {
    Optional<PrepaidAccount> findByMeterId(Long meterId);
    Optional<PrepaidAccount> findByCustomerId(Long customerId);
}
