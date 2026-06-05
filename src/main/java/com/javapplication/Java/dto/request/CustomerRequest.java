package com.javapplication.Java.dto.request;

import com.javapplication.Java.enums.AccountStatus;
import com.javapplication.Java.util.ValidationConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Customer registration/update with validated National ID and Rwanda phone format. */
@Data
public class CustomerRequest {
    @NotBlank(message = "Full names are required")
    @Size(min = ValidationConstants.FULL_NAME_MIN, max = ValidationConstants.FULL_NAME_MAX,
            message = ValidationConstants.FULL_NAME_MESSAGE)
    private String fullNames;

    @NotBlank
    @Pattern(regexp = ValidationConstants.NATIONAL_ID_PATTERN, message = ValidationConstants.NATIONAL_ID_MESSAGE)
    private String nationalId;

    @NotBlank
    @Email(message = "Valid email is required")
    private String email;

    @Pattern(regexp = ValidationConstants.COUNTRY_CODE_PATTERN, message = ValidationConstants.COUNTRY_CODE_MESSAGE)
    private String countryCode = ValidationConstants.DEFAULT_COUNTRY_CODE;

    @NotBlank
    @Pattern(regexp = ValidationConstants.PHONE_NUMBER_PATTERN, message = ValidationConstants.PHONE_NUMBER_MESSAGE)
    private String phoneNumber;

    @NotBlank(message = "Address is required")
    @Size(min = ValidationConstants.ADDRESS_MIN, max = ValidationConstants.ADDRESS_MAX,
            message = ValidationConstants.ADDRESS_MESSAGE)
    private String address;

    private AccountStatus status;
}
