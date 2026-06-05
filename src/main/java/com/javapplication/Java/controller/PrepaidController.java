package com.javapplication.Java.controller;

import com.javapplication.Java.dto.request.PrepaidTopUpRequest;
import com.javapplication.Java.entity.PrepaidAccount;
import com.javapplication.Java.service.PrepaidService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * Prepaid billing: top-up balance for electricity/water prepaid meters.
 */
@RestController
@RequestMapping("/api/prepaid")
@RequiredArgsConstructor
@Tag(name = "Prepaid Billing", description = "Prepaid balance top-up and inquiry")
@SecurityRequirement(name = "Bearer Authentication")
@Validated
public class PrepaidController {

    private final PrepaidService prepaidService;

    @GetMapping("/meter/{meterId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_FINANCE', 'ROLE_CUSTOMER')")
    @Operation(summary = "Get prepaid balance by meter")
    public ResponseEntity<PrepaidAccount> getBalance(@PathVariable @Positive Long meterId) {
        return ResponseEntity.ok(prepaidService.getByMeterId(meterId));
    }

    @PostMapping("/top-up")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_FINANCE')")
    @Operation(summary = "Top up prepaid meter balance")
    public ResponseEntity<PrepaidAccount> topUp(@Valid @RequestBody PrepaidTopUpRequest request) {
        return ResponseEntity.ok(prepaidService.topUp(request));
    }
}
