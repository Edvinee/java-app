package com.javapplication.Java.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/** Consumption band definition for tier-based tariff pricing. */
@Data
public class TariffTierRequest {
    @NotNull(message = "Minimum units is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Minimum units cannot be negative")
    private BigDecimal minUnits;

    @DecimalMin(value = "0.0", inclusive = true, message = "Maximum units cannot be negative")
    private BigDecimal maxUnits;

    @NotNull(message = "Rate per unit is required")
    @DecimalMin(value = "0.01", message = "Rate per unit must be greater than zero")
    private BigDecimal ratePerUnit;

    @AssertTrue(message = "Maximum units must be greater than or equal to minimum units")
    public boolean isTierRangeValid() {
        if (minUnits == null || maxUnits == null) {
            return true;
        }
        return maxUnits.compareTo(minUnits) >= 0;
    }
}
