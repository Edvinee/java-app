package com.javapplication.Java.dto.request;

import com.javapplication.Java.enums.PaymentMethod;
import com.javapplication.Java.util.ValidationConstants;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Payment recording with bill reference and positive amount validation. */
@Data
public class PaymentRequest {
    @NotBlank(message = "Bill reference is required")
    @Pattern(regexp = ValidationConstants.BILL_REFERENCE_PATTERN, message = ValidationConstants.BILL_REFERENCE_MESSAGE)
    private String billReference;

    @NotNull(message = "Payment amount is required")
    @DecimalMin(value = "0.01", message = "Payment amount must be greater than zero")
    private BigDecimal amountPaid;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    @PastOrPresent(message = "Payment date cannot be in the future")
    private LocalDateTime paymentDate;
}
