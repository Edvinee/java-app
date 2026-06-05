package com.javapplication.Java.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.javapplication.Java.enums.AccountStatus;
import com.javapplication.Java.enums.Role;
import com.javapplication.Java.util.ValidationConstants;
import jakarta.persistence.*;
import lombok.*;

/**
 * System user with JWT authentication. Phone uses country code (+250 default) and local number.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_names", nullable = false)
    private String fullNames;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "country_code", nullable = false)
    @Builder.Default
    private String countryCode = ValidationConstants.DEFAULT_COUNTRY_CODE;

    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    @JsonIgnore
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status;

    @OneToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /** Full international phone e.g. +250788123456 */
    public String getFullPhoneNumber() {
        return countryCode + phoneNumber;
    }
}
