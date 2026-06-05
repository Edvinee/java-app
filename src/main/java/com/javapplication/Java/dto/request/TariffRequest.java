package com.javapplication.Java.dto.request;

import com.javapplication.Java.enums.MeterType;
import com.javapplication.Java.enums.TariffType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Tariff creation/update with rates, charges, and optional tiers. */
@Data
public class TariffRequest {
    @NotNull(message = "Meter type is required")
    private MeterType meterType;

    @NotNull(message = "Tariff type is required")
    private TariffType tariffType;

    @DecimalMin(value = "0.01", message = "Rate per unit must be greater than zero")
    private BigDecimal ratePerUnit;

    @NotNull(message = "Fixed charge is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Fixed charge cannot be negative")
    private BigDecimal fixedCharge;

    @NotNull(message = "VAT rate is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "VAT rate cannot be negative")
    @DecimalMax(value = "100.0", message = "VAT rate cannot exceed 100%")
    private BigDecimal vatRate;

    @NotNull(message = "Penalty rate is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Penalty rate cannot be negative")
    @DecimalMax(value = "100.0", message = "Penalty rate cannot exceed 100%")
    private BigDecimal penaltyRate;

    @NotNull(message = "Effective from date is required")
    private LocalDate effectiveFrom;

    @Valid
    private List<TariffTierRequest> tiers;

    @AssertTrue(message = "Rate per unit is required for flat tariffs")
    public boolean isFlatRateValid() {
        if (tariffType == TariffType.FLAT) {
            return ratePerUnit != null && ratePerUnit.compareTo(BigDecimal.ZERO) > 0;
        }
        return true;
    }

    @AssertTrue(message = "At least one tier is required for tier-based tariffs")
    public boolean isTieredTariffValid() {
        if (tariffType == TariffType.TIER_BASED) {
            return tiers != null && !tiers.isEmpty();
        }
        return true;
    }
}
