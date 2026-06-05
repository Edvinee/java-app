package com.javapplication.Java.dto.response;

import com.javapplication.Java.entity.Bill;
import com.javapplication.Java.entity.MeterReading;
import com.javapplication.Java.enums.BillingMode;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Unified response after capturing a meter reading (postpaid bill or prepaid deduction).
 */
@Data
@Builder
public class MeterReadingResponse {
    private MeterReading reading;
    private BillingMode billingMode;
    private Bill bill;
    private BigDecimal prepaidCharge;
    private BigDecimal remainingPrepaidBalance;
    private String message;
}
