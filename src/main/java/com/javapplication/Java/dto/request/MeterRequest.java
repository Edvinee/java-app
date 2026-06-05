package com.javapplication.Java.dto.request;

import com.javapplication.Java.enums.AccountStatus;
import com.javapplication.Java.enums.BillingMode;
import com.javapplication.Java.enums.MeterType;
import com.javapplication.Java.util.ValidationConstants;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;

/** Meter registration with validated installation date and unique meter number. */
@Data
public class MeterRequest {
    @NotBlank
    @Pattern(regexp = ValidationConstants.METER_NUMBER_PATTERN, message = ValidationConstants.METER_NUMBER_MESSAGE)
    private String meterNumber;

    @NotNull(message = "Meter type is required")
    private MeterType meterType;

    private BillingMode billingMode;

    @NotNull(message = "Installation date is required")
    @PastOrPresent(message = "Installation date cannot be in the future")
    private LocalDate installationDate;

    private AccountStatus status;

    @NotNull(message = "Customer ID is required")
    @Positive(message = ValidationConstants.POSITIVE_ID_MESSAGE)
    private Long customerId;

    @AssertTrue(message = ValidationConstants.INSTALLATION_DATE_MESSAGE)
    public boolean isInstallationDateValid() {
        if (installationDate == null) {
            return true;
        }
        return !installationDate.isBefore(LocalDate.of(1990, 1, 1));
    }
}
