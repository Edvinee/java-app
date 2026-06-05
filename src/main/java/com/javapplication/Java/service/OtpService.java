package com.javapplication.Java.service;

import com.javapplication.Java.entity.OtpVerification;
import com.javapplication.Java.entity.User;
import com.javapplication.Java.exception.BusinessRuleException;
import com.javapplication.Java.exception.ResourceNotFoundException;
import com.javapplication.Java.repository.OtpVerificationRepository;
import com.javapplication.Java.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

/**
 * Generates, emails and validates 6-digit OTP codes.
 * OTP is always sent to the user's registered email address.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {

    private final OtpVerificationRepository otpRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Value("${otp.expiration-minutes:5}")
    private int expirationMinutes;

    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public OtpVerification generateAndSendOtp(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        otpRepository.deleteByEmailAndUsedFalse(email);

        String code = String.format("%06d", secureRandom.nextInt(1_000_000));
        LocalDateTime now = LocalDateTime.now();

        OtpVerification otp = OtpVerification.builder()
                .email(email)
                .code(code)
                .expiresAt(now.plusMinutes(expirationMinutes))
                .used(false)
                .createdAt(now)
                .build();

        otpRepository.save(otp);

        String message = String.format(
                "Dear %s,%n%nYour WASAC/REG Utility Billing System login OTP is: %s%n%n"
                        + "This code expires in %d minutes. Do not share it with anyone.%n%n"
                        + "If you did not request this code, please ignore this email.",
                user.getFullNames(), code, expirationMinutes);

        emailService.sendNotification(email, "Your Login OTP - Utility Billing System", message);
        log.info("Login OTP sent to {}: {} (valid {} minutes)", email, code, expirationMinutes);
        return otp;
    }

    @Transactional
    public void verifyOtp(String email, String code) {
        OtpVerification otp = otpRepository
                .findTopByEmailAndCodeAndUsedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
                        email, code, LocalDateTime.now())
                .orElseThrow(() -> new BusinessRuleException("Invalid or expired OTP"));

        otp.setUsed(true);
        otpRepository.save(otp);
    }

    public String maskEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 2) {
            return "***" + email.substring(at);
        }
        return email.substring(0, 2) + "***" + email.substring(at);
    }
}
