package com.javapplication.Java.controller;

import com.javapplication.Java.dto.request.LoginRequest;
import com.javapplication.Java.dto.request.RegisterRequest;
import com.javapplication.Java.dto.request.ResendOtpRequest;
import com.javapplication.Java.dto.request.VerifyOtpRequest;
import com.javapplication.Java.dto.response.AuthResponse;
import com.javapplication.Java.dto.response.OtpResponse;
import com.javapplication.Java.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * Registration (any role), OTP login and JWT token issuance.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Register, OTP Login and JWT APIs")
@Validated
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register user with any role — sends OTP (no token required)")
    public ResponseEntity<OtpResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Step 1: Validate credentials — OTP sent to the user's registered email")
    public ResponseEntity<OtpResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/verify-otp")
    @Operation(summary = "Step 2: Verify OTP and receive JWT token")
    public ResponseEntity<AuthResponse> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        return ResponseEntity.ok(authService.verifyOtp(request));
    }

    @PostMapping("/resend-otp")
    @Operation(summary = "Resend OTP to the user's registered email")
    public ResponseEntity<OtpResponse> resendOtp(@Valid @RequestBody ResendOtpRequest request) {
        return ResponseEntity.ok(authService.resendOtp(request));
    }
}
