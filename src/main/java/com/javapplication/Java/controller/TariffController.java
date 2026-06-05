package com.javapplication.Java.controller;

import com.javapplication.Java.dto.request.TariffRequest;
import com.javapplication.Java.entity.Tariff;
import com.javapplication.Java.enums.MeterType;
import com.javapplication.Java.service.TariffService;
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
 * REST endpoints for tariff and tier configuration.
 */
@RestController
@RequestMapping("/api/tariffs")
@RequiredArgsConstructor
@Tag(name = "Tariff Configuration", description = "Tariff, tax, and penalty configuration APIs")
@SecurityRequirement(name = "Bearer Authentication")
@Validated
public class TariffController {

    private final TariffService tariffService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_FINANCE')")
    @Operation(summary = "Get all tariffs")
    public ResponseEntity<List<Tariff>> getAllTariffs() {
        return ResponseEntity.ok(tariffService.getAllTariffs());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_FINANCE')")
    @Operation(summary = "Get tariff by ID")
    public ResponseEntity<Tariff> getTariffById(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(tariffService.getTariffById(id));
    }

    @GetMapping("/type/{meterType}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_FINANCE')")
    @Operation(summary = "Get tariffs by meter type")
    public ResponseEntity<List<Tariff>> getTariffsByType(@PathVariable MeterType meterType) {
        return ResponseEntity.ok(tariffService.getTariffsByMeterType(meterType));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Configure new tariff version (Admin only)")
    public ResponseEntity<Tariff> createTariff(@Valid @RequestBody TariffRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tariffService.createTariff(request));
    }
}
