package com.javapplication.Java.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.javapplication.Java.enums.AccountStatus;
import com.javapplication.Java.enums.BillingMode;
import com.javapplication.Java.enums.MeterType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * Utility meter assigned to a customer. Supports postpaid (water) and prepaid/postpaid electricity.
 */
@Entity
@Table(name = "meters")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Meter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "meter_number", nullable = false, unique = true)
    private String meterNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "meter_type", nullable = false)
    private MeterType meterType;

    @Enumerated(EnumType.STRING)
    @Column(name = "billing_mode", nullable = false)
    private BillingMode billingMode;

    @Column(name = "installation_date", nullable = false)
    private LocalDate installationDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    @JsonIgnoreProperties({"meters", "hibernateLazyInitializer", "handler"})
    private Customer customer;
}
