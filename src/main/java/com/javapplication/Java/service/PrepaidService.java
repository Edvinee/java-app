package com.javapplication.Java.service;

import com.javapplication.Java.dto.request.PrepaidTopUpRequest;
import com.javapplication.Java.entity.*;
import com.javapplication.Java.enums.BillingMode;
import com.javapplication.Java.exception.BusinessRuleException;
import com.javapplication.Java.exception.ResourceNotFoundException;
import com.javapplication.Java.repository.PrepaidAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;

/**
 * Manages prepaid electricity/water balances: top-up and consumption deduction.
 */
@Service
@RequiredArgsConstructor
public class PrepaidService {

    private final PrepaidAccountRepository prepaidAccountRepository;
    private final MeterService meterService;
    private final TariffService tariffService;
    private final NotificationService notificationService;

    public PrepaidAccount getByMeterId(Long meterId) {
        return prepaidAccountRepository.findByMeterId(meterId)
                .orElseThrow(() -> new ResourceNotFoundException("Prepaid account not found for meter"));
    }

    @Transactional
    public PrepaidAccount initializeAccount(Meter meter) {
        if (meter.getBillingMode() != BillingMode.PREPAID) {
            throw new BusinessRuleException("Prepaid account only applies to PREPAID meters");
        }
        return prepaidAccountRepository.findByMeterId(meter.getId()).orElseGet(() ->
                prepaidAccountRepository.save(PrepaidAccount.builder()
                        .meter(meter)
                        .customer(meter.getCustomer())
                        .balance(BigDecimal.ZERO)
                        .lastUpdated(LocalDateTime.now())
                        .build()));
    }

    @Transactional
    public PrepaidAccount topUp(PrepaidTopUpRequest request) {
        Meter meter = meterService.getMeterById(request.getMeterId());
        if (meter.getBillingMode() != BillingMode.PREPAID) {
            throw new BusinessRuleException("Top-up only allowed for prepaid meters");
        }
        PrepaidAccount account = initializeAccount(meter);
        account.setBalance(account.getBalance().add(request.getAmount()));
        account.setLastUpdated(LocalDateTime.now());
        PrepaidAccount saved = prepaidAccountRepository.save(account);

        String message = String.format(
                "Dear %s, Your prepaid %s meter (%s) has been topped up with %s FRW. New balance: %s FRW.",
                meter.getCustomer().getFullNames(),
                meter.getMeterType(),
                meter.getMeterNumber(),
                request.getAmount(),
                saved.getBalance());
        notificationService.createAndEmailNotification(meter.getCustomer(), null, message);
        return saved;
    }

    @Transactional
    public PrepaidAccount deductForReading(MeterReading reading) {
        Meter meter = reading.getMeter();
        PrepaidAccount account = initializeAccount(meter);

        Tariff tariff = tariffService.getApplicableTariff(meter.getMeterType(), reading.getReadingDate());
        BigDecimal charge = tariffService.calculateTotalCharge(tariff, reading.getConsumption());

        if (account.getBalance().compareTo(charge) < 0) {
            throw new BusinessRuleException(
                    "Insufficient prepaid balance. Required: " + charge + " FRW, Available: " + account.getBalance() + " FRW");
        }

        account.setBalance(account.getBalance().subtract(charge));
        account.setLastUpdated(LocalDateTime.now());
        PrepaidAccount saved = prepaidAccountRepository.save(account);

        YearMonth period = YearMonth.of(reading.getBillingYear(), reading.getBillingMonth());
        String message = String.format(
                "Dear %s, Your %s/%s prepaid utility consumption of %s FRW has been successfully processed. Remaining balance: %s FRW.",
                meter.getCustomer().getFullNames(),
                period.getMonthValue(),
                period.getYear(),
                charge,
                saved.getBalance());
        notificationService.createAndEmailNotification(meter.getCustomer(), null, message);
        return saved;
    }
}
