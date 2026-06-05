package com.javapplication.Java.repository;

import com.javapplication.Java.entity.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

/** Repository for email OTP codes used during login. */
public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {

    Optional<OtpVerification> findTopByEmailAndCodeAndUsedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
            String email, String code, LocalDateTime now);

    void deleteByEmailAndUsedFalse(String email);
}
