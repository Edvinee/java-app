package com.javapplication.Java.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Consumption band with min/max units and rate for tier-based tariffs.
 */
@Entity
@Table(name = "tariff_tiers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TariffTier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tariff_id", nullable = false)
    private Tariff tariff;

    @Column(name = "min_units", nullable = false, precision = 12, scale = 2)
    private BigDecimal minUnits;

    @Column(name = "max_units", precision = 12, scale = 2)
    private BigDecimal maxUnits;

    @Column(name = "rate_per_unit", nullable = false, precision = 12, scale = 2)
    private BigDecimal ratePerUnit;
}
