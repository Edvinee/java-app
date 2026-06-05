package com.javapplication.Java.controller;

import com.javapplication.Java.entity.Bill;
import com.javapplication.Java.service.BillService;
import com.javapplication.Java.util.ValidationConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST endpoints for bill listing, approval, and status management.
 */
@RestController
@RequestMapping("/api/bills")
@RequiredArgsConstructor
@Tag(name = "Billing", description = "Bill management and approval APIs")
@SecurityRequirement(name = "Bearer Authentication")
@Validated
public class BillController {

    private final BillService billService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_FINANCE')")
    @Operation(summary = "Get all bills")
    public ResponseEntity<List<Bill>> getAllBills() {
        return ResponseEntity.ok(billService.getAllBills());
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_FINANCE')")
    @Operation(summary = "Get pending bills for approval")
    public ResponseEntity<List<Bill>> getPendingBills() {
        return ResponseEntity.ok(billService.getPendingBills());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_FINANCE', 'ROLE_CUSTOMER')")
    @Operation(summary = "Get bill by ID")
    public ResponseEntity<Bill> getBillById(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(billService.getBillById(id));
    }

    @GetMapping("/reference/{reference}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_FINANCE', 'ROLE_CUSTOMER')")
    @Operation(summary = "Get bill by reference")
    public ResponseEntity<Bill> getBillByReference(
            @PathVariable @Pattern(regexp = ValidationConstants.BILL_REFERENCE_PATTERN,
                    message = ValidationConstants.BILL_REFERENCE_MESSAGE) String reference) {
        return ResponseEntity.ok(billService.getBillByReference(reference));
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_FINANCE', 'ROLE_CUSTOMER')")
    @Operation(summary = "Get bills by customer")
    public ResponseEntity<List<Bill>> getBillsByCustomer(@PathVariable @Positive Long customerId) {
        return ResponseEntity.ok(billService.getBillsByCustomer(customerId));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_FINANCE')")
    @Operation(summary = "Approve a pending bill")
    public ResponseEntity<Bill> approveBill(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(billService.approveBill(id));
    }
}
