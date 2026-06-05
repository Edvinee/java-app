package com.javapplication.Java.repository;

import com.javapplication.Java.entity.Tariff;
import com.javapplication.Java.enums.MeterType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** JPA access for tariff plans and active pricing lookups. */
public interface TariffRepository extends JpaRepository<Tariff, Long> {
    List<Tariff> findByMeterTypeOrderByVersionDesc(MeterType meterType);
    Optional<Tariff> findTopByMeterTypeAndEffectiveFromLessThanEqualOrderByVersionDesc(
            MeterType meterType, LocalDate effectiveDate);
    Optional<Tariff> findTopByMeterTypeOrderByVersionDesc(MeterType meterType);
}
