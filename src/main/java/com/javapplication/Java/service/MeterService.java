package com.javapplication.Java.service;

import com.javapplication.Java.dto.request.MeterRequest;
import com.javapplication.Java.entity.Customer;
import com.javapplication.Java.entity.Meter;
import com.javapplication.Java.entity.PrepaidAccount;
import com.javapplication.Java.enums.AccountStatus;
import com.javapplication.Java.enums.BillingMode;
import com.javapplication.Java.enums.MeterType;
import com.javapplication.Java.exception.BusinessRuleException;
import com.javapplication.Java.exception.ResourceNotFoundException;
import com.javapplication.Java.repository.MeterRepository;
import com.javapplication.Java.repository.PrepaidAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Meter lifecycle: assign to customer, validate installation date, set billing mode.
 */
@Service
@RequiredArgsConstructor
public class MeterService {

    private final MeterRepository meterRepository;
    private final CustomerService customerService;
    private final PrepaidAccountRepository prepaidAccountRepository;

    public List<Meter> getAllMeters() {
        return meterRepository.findAll();
    }

    public Meter getMeterById(Long id) {
        return meterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meter not found"));
    }

    public List<Meter> getMetersByCustomer(Long customerId) {
        return meterRepository.findByCustomerId(customerId);
    }

    @Transactional
    public Meter createMeter(MeterRequest request) {
        validateInstallationDate(request.getInstallationDate(), request.getCustomerId());

        if (meterRepository.existsByMeterNumber(request.getMeterNumber())) {
            throw new BusinessRuleException("Meter number already exists");
        }

        Customer customer = customerService.getCustomerById(request.getCustomerId());
        BillingMode billingMode = resolveBillingMode(request);

        Meter meter = Meter.builder()
                .meterNumber(request.getMeterNumber())
                .meterType(request.getMeterType())
                .billingMode(billingMode)
                .installationDate(request.getInstallationDate())
                .status(request.getStatus() != null ? request.getStatus() : AccountStatus.ACTIVE)
                .customer(customer)
                .build();

        meter = meterRepository.save(meter);
        if (billingMode == BillingMode.PREPAID) {
            initializePrepaidAccount(meter, customer);
        }
        return meter;
    }

    @Transactional
    public Meter updateMeter(Long id, MeterRequest request) {
        Meter meter = getMeterById(id);
        validateInstallationDate(request.getInstallationDate(), meter.getCustomer().getId());

        if (!meter.getMeterNumber().equals(request.getMeterNumber())
                && meterRepository.existsByMeterNumber(request.getMeterNumber())) {
            throw new BusinessRuleException("Meter number already exists");
        }
        meter.setMeterNumber(request.getMeterNumber());
        meter.setMeterType(request.getMeterType());
        meter.setInstallationDate(request.getInstallationDate());
        if (request.getBillingMode() != null) {
            meter.setBillingMode(request.getBillingMode());
        }
        if (request.getStatus() != null) {
            meter.setStatus(request.getStatus());
        }
        return meterRepository.save(meter);
    }

    private BillingMode resolveBillingMode(MeterRequest request) {
        if (request.getBillingMode() != null) {
            return request.getBillingMode();
        }
        // Water is postpaid by default; electricity defaults to prepaid (legacy REG model)
        return request.getMeterType() == MeterType.WATER ? BillingMode.POSTPAID : BillingMode.PREPAID;
    }

    private void validateInstallationDate(LocalDate installationDate, Long customerId) {
        if (installationDate.isAfter(LocalDate.now())) {
            throw new BusinessRuleException("Installation date cannot be in the future");
        }
        if (installationDate.isBefore(LocalDate.of(1990, 1, 1))) {
            throw new BusinessRuleException("Installation date is not valid");
        }
        customerService.getCustomerById(customerId);
    }

    private void initializePrepaidAccount(Meter meter, Customer customer) {
        prepaidAccountRepository.findByMeterId(meter.getId()).orElseGet(() ->
                prepaidAccountRepository.save(PrepaidAccount.builder()
                        .meter(meter)
                        .customer(customer)
                        .balance(BigDecimal.ZERO)
                        .lastUpdated(LocalDateTime.now())
                        .build()));
    }
}
