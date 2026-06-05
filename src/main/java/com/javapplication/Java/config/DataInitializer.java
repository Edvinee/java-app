package com.javapplication.Java.config;

import com.javapplication.Java.entity.Customer;
import com.javapplication.Java.entity.Meter;
import com.javapplication.Java.entity.Tariff;
import com.javapplication.Java.entity.User;
import com.javapplication.Java.enums.AccountStatus;
import com.javapplication.Java.enums.BillingMode;
import com.javapplication.Java.enums.MeterType;
import com.javapplication.Java.enums.Role;
import com.javapplication.Java.enums.TariffType;
import com.javapplication.Java.repository.CustomerRepository;
import com.javapplication.Java.repository.MeterRepository;
import com.javapplication.Java.repository.TariffRepository;
import com.javapplication.Java.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Seeds test users (all roles), a sample customer with meter, and default tariffs on startup.
 */
@Component
@Order(2)
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final MeterRepository meterRepository;
    private final TariffRepository tariffRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        seedTestUsers();
        seedDefaultTariffs();
        log.info("=== Test credentials (login → verify OTP → use JWT in Swagger) ===");
        log.info("ADMIN:    admin@wasac.rw / Admin@1234!");
        log.info("ADMIN:    nyirabisabokarangwaedvine@gmail.com / Admin@1234! (OTP inbox)");
        log.info("OPERATOR: operator@wasac.rw / Operator@123");
        log.info("FINANCE:  finance@wasac.rw / Finance@123");
        log.info("CUSTOMER: customer@wasac.rw / Customer@123 (customer profile + meter WTR-SEED-2025)");
    }

    private void seedTestUsers() {
        seedUser("admin@wasac.rw", "WASAC Admin", "788000001", "Admin@1234!", Role.ROLE_ADMIN, null);
        seedUser("nyirabisabokarangwaedvine@gmail.com", "System Administrator", "788000000",
                "Admin@1234!", Role.ROLE_ADMIN, null);
        seedUser("operator@wasac.rw", "WASAC Operator", "788000002", "Operator@123", Role.ROLE_OPERATOR, null);
        seedUser("finance@wasac.rw", "WASAC Finance Officer", "788000003", "Finance@123", Role.ROLE_FINANCE, null);
        seedCustomerUser();
    }

    private void seedCustomerUser() {
        if (userRepository.existsByEmail("customer@wasac.rw")) {
            return;
        }

        Customer customer = customerRepository.findByNationalId("1199880099990001")
                .orElseGet(() -> customerRepository.save(Customer.builder()
                        .fullNames("Seed Test Customer")
                        .nationalId("1199880099990001")
                        .email("customer@wasac.rw")
                        .countryCode("+250")
                        .phoneNumber("788000004")
                        .address("Kigali, Nyarugenge, Test Street 1")
                        .status(AccountStatus.ACTIVE)
                        .build()));

        if (!meterRepository.existsByMeterNumber("WTR-SEED-2025")) {
            meterRepository.save(Meter.builder()
                    .meterNumber("WTR-SEED-2025")
                    .meterType(MeterType.WATER)
                    .billingMode(BillingMode.POSTPAID)
                    .installationDate(LocalDate.of(2024, 6, 1))
                    .status(AccountStatus.ACTIVE)
                    .customer(customer)
                    .build());
        }

        seedUser("customer@wasac.rw", "Seed Test Customer", "788000004",
                "Customer@123", Role.ROLE_CUSTOMER, customer);
    }

    private void seedUser(String email, String fullNames, String phone, String rawPassword,
                          Role role, Customer customer) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        User user = User.builder()
                .fullNames(fullNames)
                .email(email)
                .countryCode("+250")
                .phoneNumber(phone)
                .password(passwordEncoder.encode(rawPassword))
                .role(role)
                .status(AccountStatus.ACTIVE)
                .customer(customer)
                .build();
        userRepository.save(user);
        log.info("Seeded {} user: {} / {}", role, email, rawPassword);
    }

    private void seedDefaultTariffs() {
        if (tariffRepository.count() == 0) {
            Tariff waterTariff = Tariff.builder()
                    .meterType(MeterType.WATER)
                    .tariffType(TariffType.FLAT)
                    .ratePerUnit(new BigDecimal("500"))
                    .fixedCharge(new BigDecimal("2000"))
                    .vatRate(new BigDecimal("18"))
                    .penaltyRate(new BigDecimal("5"))
                    .version(1)
                    .effectiveFrom(LocalDate.of(2025, 1, 1))
                    .build();

            Tariff electricityTariff = Tariff.builder()
                    .meterType(MeterType.ELECTRICITY)
                    .tariffType(TariffType.FLAT)
                    .ratePerUnit(new BigDecimal("120"))
                    .fixedCharge(new BigDecimal("1500"))
                    .vatRate(new BigDecimal("18"))
                    .penaltyRate(new BigDecimal("5"))
                    .version(1)
                    .effectiveFrom(LocalDate.of(2025, 1, 1))
                    .build();

            tariffRepository.save(waterTariff);
            tariffRepository.save(electricityTariff);
            log.info("Default water and electricity tariffs seeded");
        }
    }
}
