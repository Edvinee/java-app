package com.javapplication.Java.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

/** Request body for topping up a prepaid meter balance. */
@Data
public class PrepaidTopUpRequest {
    @NotNull(message = "Meter ID is required")
    @Positive(message = "Meter ID must be a positive number")
    private Long meterId;

    @NotNull(message = "Top-up amount is required")
    @DecimalMin(value = "1.0", message = "Top-up amount must be at least 1 FRW")
    @DecimalMax(value = "10000000.0", message = "Top-up amount cannot exceed 10,000,000 FRW")
    private BigDecimal amount;
}
