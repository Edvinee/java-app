package com.javapplication.Java.repository;

import com.javapplication.Java.entity.MeterReading;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** JPA access for meter consumption readings. */
public interface MeterReadingRepository extends JpaRepository<MeterReading, Long> {
    boolean existsByMeterIdAndBillingMonthAndBillingYear(Long meterId, Integer month, Integer year);
    List<MeterReading> findByMeterIdOrderByReadingDateDesc(Long meterId);
    Optional<MeterReading> findTopByMeterIdOrderByReadingDateDesc(Long meterId);
}
