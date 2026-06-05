package com.javapplication.Java.dto.request;

import com.javapplication.Java.enums.Role;
import com.javapplication.Java.util.ValidationConstants;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Public registration for any role. Customers may link an existing profile or create a new one. */
@Data
public class RegisterRequest {
    @NotBlank(message = "Full names are required")
    @Size(min = ValidationConstants.FULL_NAME_MIN, max = ValidationConstants.FULL_NAME_MAX,
            message = ValidationConstants.FULL_NAME_MESSAGE)
    private String fullNames;

    @NotBlank
    @Email(message = "Valid email is required")
    private String email;

    @Pattern(regexp = ValidationConstants.COUNTRY_CODE_PATTERN, message = ValidationConstants.COUNTRY_CODE_MESSAGE)
    private String countryCode = ValidationConstants.DEFAULT_COUNTRY_CODE;

    @NotBlank
    @Pattern(regexp = ValidationConstants.PHONE_NUMBER_PATTERN, message = ValidationConstants.PHONE_NUMBER_MESSAGE)
    private String phoneNumber;

    @NotBlank
    @Pattern(regexp = ValidationConstants.PASSWORD_PATTERN, message = ValidationConstants.PASSWORD_MESSAGE)
    private String password;

    @NotNull(message = "Role is required")
    private Role role;

    /** Link to an existing customer record (ROLE_CUSTOMER only). */
    private Long customerId;

    /** Required when ROLE_CUSTOMER and customerId is not provided. */
    @Pattern(regexp = ValidationConstants.NATIONAL_ID_PATTERN, message = ValidationConstants.NATIONAL_ID_MESSAGE)
    private String nationalId;

    @Size(min = ValidationConstants.ADDRESS_MIN, max = ValidationConstants.ADDRESS_MAX,
            message = ValidationConstants.ADDRESS_MESSAGE)
    private String address;

    @AssertTrue(message = "Customer ID must be positive when provided")
    public boolean isCustomerIdValid() {
        return customerId == null || customerId > 0;
    }

    @AssertTrue(message = "For ROLE_CUSTOMER provide customerId OR both nationalId and address")
    public boolean isCustomerProfileValid() {
        if (role != Role.ROLE_CUSTOMER) {
            return customerId == null;
        }
        if (customerId != null) {
            return true;
        }
        return nationalId != null && !nationalId.isBlank()
                && address != null && !address.isBlank();
    }
}
