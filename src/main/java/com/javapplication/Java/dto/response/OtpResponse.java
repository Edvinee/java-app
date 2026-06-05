package com.javapplication.Java.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/** Response after credentials validated and OTP sent to email. */
@Data
@Builder
@AllArgsConstructor
public class OtpResponse {
    private String message;
    private String email;
    private int expiresInMinutes;
}
