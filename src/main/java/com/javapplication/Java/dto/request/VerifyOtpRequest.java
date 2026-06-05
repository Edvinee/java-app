package com.javapplication.Java.dto.request;

import com.javapplication.Java.util.ValidationConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/** Request to verify email OTP and complete login. */
@Data
public class VerifyOtpRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Valid email is required")
    private String email;

    @NotBlank(message = "OTP is required")
    @Pattern(regexp = ValidationConstants.OTP_PATTERN, message = ValidationConstants.OTP_MESSAGE)
    private String otp;
}
