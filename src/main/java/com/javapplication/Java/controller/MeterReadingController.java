package com.javapplication.Java.controller;

import com.javapplication.Java.dto.request.MeterReadingRequest;
import com.javapplication.Java.dto.response.MeterReadingResponse;
import com.javapplication.Java.entity.MeterReading;
import com.javapplication.Java.service.MeterReadingService;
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
 * Operator endpoints for capturing monthly meter readings.
 */
@RestController
@RequestMapping("/api/meter-readings")
@RequiredArgsConstructor
@Tag(name = "Meter Reading", description = "Meter reading capture APIs")
@SecurityRequirement(name = "Bearer Authentication")
@Validated
public class MeterReadingController {

    private final MeterReadingService meterReadingService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_OPERATOR', 'ROLE_FINANCE')")
    @Operation(summary = "Get all meter readings")
    public ResponseEntity<List<MeterReading>> getAllReadings() {
        return ResponseEntity.ok(meterReadingService.getAllReadings());
    }

    @GetMapping("/meter/{meterId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_OPERATOR', 'ROLE_FINANCE')")
    @Operation(summary = "Get readings by meter")
    public ResponseEntity<List<MeterReading>> getReadingsByMeter(@PathVariable @Positive Long meterId) {
        return ResponseEntity.ok(meterReadingService.getReadingsByMeter(meterId));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_OPERATOR')")
    @Operation(summary = "Capture meter reading — postpaid generates bill, prepaid deducts balance")
    public ResponseEntity<MeterReadingResponse> captureReading(@Valid @RequestBody MeterReadingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(meterReadingService.captureReading(request));
    }
}
