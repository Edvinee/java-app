package com.javapplication.Java.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Operator meter reading capture with date and consumption validation. */
@Data
public class MeterReadingRequest {
    @NotNull(message = "Meter ID is required")
    @Positive(message = "Meter ID must be a positive number")
    private Long meterId;

    @NotNull(message = "Previous reading is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Previous reading cannot be negative")
    private BigDecimal previousReading;

    @NotNull(message = "Current reading is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Current reading cannot be negative")
    private BigDecimal currentReading;

    @NotNull(message = "Reading date is required")
    @PastOrPresent(message = "Reading date cannot be in the future")
    private LocalDate readingDate;

    @AssertTrue(message = "Current reading must be greater than previous reading")
    public boolean isReadingProgressionValid() {
        if (previousReading == null || currentReading == null) {
            return true;
        }
        return currentReading.compareTo(previousReading) > 0;
    }
}
