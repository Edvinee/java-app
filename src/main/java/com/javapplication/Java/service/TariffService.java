package com.javapplication.Java.service;

import com.javapplication.Java.dto.request.TariffRequest;
import com.javapplication.Java.dto.request.TariffTierRequest;
import com.javapplication.Java.entity.Tariff;
import com.javapplication.Java.entity.TariffTier;
import com.javapplication.Java.enums.MeterType;
import com.javapplication.Java.enums.TariffType;
import com.javapplication.Java.exception.BusinessRuleException;
import com.javapplication.Java.exception.ResourceNotFoundException;
import com.javapplication.Java.repository.TariffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/**
 * Manages tariff plans, tier definitions, and consumption cost calculation.
 */
@Service
@RequiredArgsConstructor
public class TariffService {

    private final TariffRepository tariffRepository;

    public List<Tariff> getAllTariffs() {
        return tariffRepository.findAll();
    }

    public Tariff getTariffById(Long id) {
        return tariffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tariff not found"));
    }

    public List<Tariff> getTariffsByMeterType(MeterType meterType) {
        return tariffRepository.findByMeterTypeOrderByVersionDesc(meterType);
    }

    public Tariff getApplicableTariff(MeterType meterType, LocalDate billingDate) {
        return tariffRepository
                .findTopByMeterTypeAndEffectiveFromLessThanEqualOrderByVersionDesc(meterType, billingDate)
                .orElseThrow(() -> new BusinessRuleException(
                        "No applicable tariff found for " + meterType + " on " + billingDate));
    }

    @Transactional
    public Tariff createTariff(TariffRequest request) {
        validateTariffRequest(request);

        int nextVersion = tariffRepository.findTopByMeterTypeOrderByVersionDesc(request.getMeterType())
                .map(t -> t.getVersion() + 1)
                .orElse(1);

        Tariff tariff = Tariff.builder()
                .meterType(request.getMeterType())
                .tariffType(request.getTariffType())
                .ratePerUnit(request.getRatePerUnit())
                .fixedCharge(request.getFixedCharge())
                .vatRate(request.getVatRate())
                .penaltyRate(request.getPenaltyRate())
                .version(nextVersion)
                .effectiveFrom(request.getEffectiveFrom())
                .build();

        if (request.getTariffType() == TariffType.TIER_BASED && request.getTiers() != null) {
            for (TariffTierRequest tierReq : request.getTiers()) {
                TariffTier tier = TariffTier.builder()
                        .tariff(tariff)
                        .minUnits(tierReq.getMinUnits())
                        .maxUnits(tierReq.getMaxUnits())
                        .ratePerUnit(tierReq.getRatePerUnit())
                        .build();
                tariff.getTiers().add(tier);
            }
        }

        return tariffRepository.save(tariff);
    }

    public BigDecimal calculateConsumptionCharge(Tariff tariff, BigDecimal consumption) {
        if (tariff.getTariffType() == TariffType.FLAT) {
            return consumption.multiply(tariff.getRatePerUnit()).setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal remaining = consumption;
        BigDecimal total = BigDecimal.ZERO;

        for (TariffTier tier : tariff.getTiers()) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            BigDecimal tierMax = tier.getMaxUnits() != null ? tier.getMaxUnits() : remaining;
            BigDecimal tierMin = tier.getMinUnits();
            BigDecimal tierRange = tierMax.subtract(tierMin).add(BigDecimal.ONE);
            if (tierRange.compareTo(BigDecimal.ZERO) < 0) {
                tierRange = BigDecimal.ZERO;
            }
            BigDecimal unitsInTier = remaining.min(tierRange);
            if (unitsInTier.compareTo(BigDecimal.ZERO) > 0) {
                total = total.add(unitsInTier.multiply(tier.getRatePerUnit()));
                remaining = remaining.subtract(unitsInTier);
            }
        }

        return total.setScale(2, RoundingMode.HALF_UP);
    }

    /** Total charge including fixed fee and VAT (used for prepaid deduction). */
    public BigDecimal calculateTotalCharge(Tariff tariff, BigDecimal consumption) {
        BigDecimal consumptionCharge = calculateConsumptionCharge(tariff, consumption);
        BigDecimal subtotal = consumptionCharge.add(tariff.getFixedCharge());
        BigDecimal taxAmount = subtotal.multiply(tariff.getVatRate())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return subtotal.add(taxAmount).setScale(2, RoundingMode.HALF_UP);
    }

    private void validateTariffRequest(TariffRequest request) {
        if (request.getTariffType() == TariffType.FLAT
                && (request.getRatePerUnit() == null || request.getRatePerUnit().compareTo(BigDecimal.ZERO) <= 0)) {
            throw new BusinessRuleException("Flat tariff requires a positive rate per unit");
        }
        if (request.getTariffType() == TariffType.TIER_BASED
                && (request.getTiers() == null || request.getTiers().isEmpty())) {
            throw new BusinessRuleException("Tier-based tariff requires at least one tier");
        }
    }
}
