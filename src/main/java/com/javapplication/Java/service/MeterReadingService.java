package com.javapplication.Java.service;

import com.javapplication.Java.dto.request.MeterReadingRequest;
import com.javapplication.Java.dto.response.MeterReadingResponse;
import com.javapplication.Java.entity.Meter;
import com.javapplication.Java.entity.MeterReading;
import com.javapplication.Java.entity.PrepaidAccount;
import com.javapplication.Java.enums.AccountStatus;
import com.javapplication.Java.enums.BillingMode;
import com.javapplication.Java.exception.BusinessRuleException;
import com.javapplication.Java.repository.MeterReadingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Operator capture of readings; routes to postpaid billing or prepaid deduction.
 */
@Service
@RequiredArgsConstructor
public class MeterReadingService {

    private final MeterReadingRepository meterReadingRepository;
    private final MeterService meterService;
    private final BillService billService;
    private final PrepaidService prepaidService;
    private final TariffService tariffService;

    public List<MeterReading> getReadingsByMeter(Long meterId) {
        return meterReadingRepository.findByMeterIdOrderByReadingDateDesc(meterId);
    }

    public List<MeterReading> getAllReadings() {
        return meterReadingRepository.findAll();
    }

    @Transactional
    public MeterReadingResponse captureReading(MeterReadingRequest request) {
        Meter meter = meterService.getMeterById(request.getMeterId());

        if (meter.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessRuleException("Meter must be active to capture readings");
        }
        if (request.getCurrentReading().compareTo(request.getPreviousReading()) <= 0) {
            throw new BusinessRuleException("Current reading must be greater than previous reading");
        }

        int month = request.getReadingDate().getMonthValue();
        int year = request.getReadingDate().getYear();

        if (meterReadingRepository.existsByMeterIdAndBillingMonthAndBillingYear(meter.getId(), month, year)) {
            throw new BusinessRuleException("Only one reading per meter per month/year is allowed");
        }

        BigDecimal consumption = request.getCurrentReading().subtract(request.getPreviousReading());

        MeterReading reading = MeterReading.builder()
                .meter(meter)
                .previousReading(request.getPreviousReading())
                .currentReading(request.getCurrentReading())
                .consumption(consumption)
                .readingDate(request.getReadingDate())
                .billingMonth(month)
                .billingYear(year)
                .build();

        meterReadingRepository.save(reading);

        if (meter.getBillingMode() == BillingMode.PREPAID) {
            PrepaidAccount account = prepaidService.deductForReading(reading);
            var tariff = tariffService.getApplicableTariff(meter.getMeterType(), reading.getReadingDate());
            BigDecimal charge = tariffService.calculateTotalCharge(tariff, consumption);
            return MeterReadingResponse.builder()
                    .reading(reading)
                    .billingMode(BillingMode.PREPAID)
                    .prepaidCharge(charge)
                    .remainingPrepaidBalance(account.getBalance())
                    .message("Prepaid consumption deducted successfully")
                    .build();
        }

        var bill = billService.generateBill(reading);
        return MeterReadingResponse.builder()
                .reading(reading)
                .billingMode(BillingMode.POSTPAID)
                .bill(bill)
                .message("Postpaid bill generated successfully")
                .build();
    }
}
