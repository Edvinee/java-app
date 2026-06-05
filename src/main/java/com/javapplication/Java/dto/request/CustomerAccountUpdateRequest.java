package com.javapplication.Java.dto.request;

import com.javapplication.Java.util.ValidationConstants;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Customer self-service login account update. */
@Data
public class CustomerAccountUpdateRequest {
    @Size(min = ValidationConstants.FULL_NAME_MIN, max = ValidationConstants.FULL_NAME_MAX,
            message = ValidationConstants.FULL_NAME_MESSAGE)
    private String fullNames;

    @Pattern(regexp = ValidationConstants.COUNTRY_CODE_PATTERN, message = ValidationConstants.COUNTRY_CODE_MESSAGE)
    private String countryCode;

    @Pattern(regexp = ValidationConstants.PHONE_NUMBER_PATTERN, message = ValidationConstants.PHONE_NUMBER_MESSAGE)
    private String phoneNumber;

    @Pattern(regexp = ValidationConstants.PASSWORD_PATTERN, message = ValidationConstants.PASSWORD_MESSAGE)
    private String password;
}
