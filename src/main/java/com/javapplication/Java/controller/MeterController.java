package com.javapplication.Java.controller;

import com.javapplication.Java.dto.request.MeterRequest;
import com.javapplication.Java.entity.Meter;
import com.javapplication.Java.service.MeterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST endpoints for utility meter registration and lookup.
 */
@RestController
@RequestMapping("/api/meters")
@RequiredArgsConstructor
@Tag(name = "Meter Management", description = "Utility meter management APIs")
@SecurityRequirement(name = "Bearer Authentication")
@Validated
public class MeterController {

    private final MeterService meterService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_OPERATOR', 'ROLE_FINANCE')")
    @Operation(summary = "Get all meters")
    public ResponseEntity<List<Meter>> getAllMeters() {
        return ResponseEntity.ok(meterService.getAllMeters());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_OPERATOR', 'ROLE_FINANCE')")
    @Operation(summary = "Get meter by ID")
    public ResponseEntity<Meter> getMeterById(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(meterService.getMeterById(id));
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_OPERATOR', 'ROLE_FINANCE', 'ROLE_CUSTOMER')")
    @Operation(summary = "Get meters by customer")
    public ResponseEntity<List<Meter>> getMetersByCustomer(@PathVariable @Positive Long customerId) {
        return ResponseEntity.ok(meterService.getMetersByCustomer(customerId));
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_OPERATOR')")
    @Operation(summary = "Register a new meter")
    public ResponseEntity<Meter> createMeter(@Valid @RequestBody MeterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(meterService.createMeter(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_OPERATOR')")
    @Operation(summary = "Update meter")
    public ResponseEntity<Meter> updateMeter(@PathVariable @Positive Long id, @Valid @RequestBody MeterRequest request) {
        return ResponseEntity.ok(meterService.updateMeter(id, request));
    }
}
