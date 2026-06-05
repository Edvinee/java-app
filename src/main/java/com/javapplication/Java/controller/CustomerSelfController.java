package com.javapplication.Java.controller;

import com.javapplication.Java.dto.request.CustomerAccountUpdateRequest;
import com.javapplication.Java.dto.request.CustomerProfileUpdateRequest;
import com.javapplication.Java.dto.request.CustomerRegisterRequest;
import com.javapplication.Java.dto.response.OtpResponse;
import com.javapplication.Java.entity.Customer;
import com.javapplication.Java.entity.User;
import com.javapplication.Java.service.CustomerSelfService;
import com.javapplication.Java.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * Customer self-service: register, view and update own profile and account.
 */
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Tag(name = "Customer Self-Service", description = "Customer registration and profile APIs")
@Validated
public class CustomerSelfController {

    private final CustomerSelfService customerSelfService;

    @PostMapping("/register")
    @Operation(summary = "Customer self-registration (creates profile + login account, sends OTP)")
    public ResponseEntity<OtpResponse> register(@Valid @RequestBody CustomerRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerSelfService.register(request));
    }

    @GetMapping("/me/account")
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Get logged-in customer's user account")
    public ResponseEntity<User> getMyAccount() {
        return ResponseEntity.ok(customerSelfService.getMyAccount(requireEmail()));
    }

    @GetMapping("/me/profile")
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Get logged-in customer's utility profile")
    public ResponseEntity<Customer> getMyProfile() {
        return ResponseEntity.ok(customerSelfService.getMyProfile(requireEmail()));
    }

    @PutMapping("/me/profile")
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Update logged-in customer's utility profile")
    public ResponseEntity<Customer> updateMyProfile(@Valid @RequestBody CustomerProfileUpdateRequest request) {
        return ResponseEntity.ok(customerSelfService.updateMyProfile(requireEmail(), request));
    }

    @PutMapping("/me/account")
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Update logged-in customer's account (name, phone, password)")
    public ResponseEntity<User> updateMyAccount(@Valid @RequestBody CustomerAccountUpdateRequest request) {
        return ResponseEntity.ok(customerSelfService.updateMyAccount(requireEmail(), request));
    }

    private String requireEmail() {
        String email = SecurityUtils.getCurrentUserEmail();
        if (email == null) {
            throw new org.springframework.security.access.AccessDeniedException("Not authenticated");
        }
        return email;
    }
}
