package com.javapplication.Java.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.javapplication.Java.enums.AccountStatus;
import com.javapplication.Java.util.ValidationConstants;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility customer (WASAC/REG). National ID must be unique; inactive customers cannot receive bills.
 */
@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_names", nullable = false)
    private String fullNames;

    @Column(name = "national_id", nullable = false, unique = true)
    private String nationalId;

    @Column(nullable = false)
    private String email;

    @Column(name = "country_code", nullable = false)
    @Builder.Default
    private String countryCode = ValidationConstants.DEFAULT_COUNTRY_CODE;

    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties("customer")
    @Builder.Default
    private List<Meter> meters = new ArrayList<>();

    public String getFullPhoneNumber() {
        return countryCode + phoneNumber;
    }
}
