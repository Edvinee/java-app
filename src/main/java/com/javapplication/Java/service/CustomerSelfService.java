package com.javapplication.Java.service;

import com.javapplication.Java.dto.request.CustomerAccountUpdateRequest;
import com.javapplication.Java.dto.request.CustomerProfileUpdateRequest;
import com.javapplication.Java.dto.request.CustomerRegisterRequest;
import com.javapplication.Java.dto.request.CustomerRequest;
import com.javapplication.Java.dto.request.RegisterRequest;
import com.javapplication.Java.dto.response.OtpResponse;
import com.javapplication.Java.entity.Customer;
import com.javapplication.Java.entity.User;
import com.javapplication.Java.enums.Role;
import com.javapplication.Java.exception.BusinessRuleException;
import com.javapplication.Java.exception.ResourceNotFoundException;
import com.javapplication.Java.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Customer self-registration and profile/account management.
 */
@Service
@RequiredArgsConstructor
public class CustomerSelfService {

    private final UserRepository userRepository;
    private final CustomerService customerService;
    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public OtpResponse register(CustomerRegisterRequest request) {
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setFullNames(request.getFullNames());
        registerRequest.setNationalId(request.getNationalId());
        registerRequest.setEmail(request.getEmail());
        registerRequest.setCountryCode(request.getCountryCode());
        registerRequest.setPhoneNumber(request.getPhoneNumber());
        registerRequest.setAddress(request.getAddress());
        registerRequest.setPassword(request.getPassword());
        registerRequest.setRole(Role.ROLE_CUSTOMER);
        return authService.register(registerRequest);
    }

    @Transactional(readOnly = true)
    public User getMyAccount(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));
    }

    @Transactional(readOnly = true)
    public Customer getMyProfile(String email) {
        User user = getMyAccount(email);
        if (user.getRole() != Role.ROLE_CUSTOMER || user.getCustomer() == null) {
            throw new BusinessRuleException("No customer profile linked to this account");
        }
        return customerService.getCustomerById(user.getCustomer().getId());
    }

    @Transactional
    public Customer updateMyProfile(String email, CustomerProfileUpdateRequest request) {
        User user = getMyAccount(email);
        if (user.getRole() != Role.ROLE_CUSTOMER || user.getCustomer() == null) {
            throw new BusinessRuleException("No customer profile linked to this account");
        }
        if (!email.equals(request.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("Email already registered to another account");
        }

        CustomerRequest updateRequest = new CustomerRequest();
        updateRequest.setFullNames(request.getFullNames());
        updateRequest.setNationalId(request.getNationalId());
        updateRequest.setEmail(request.getEmail());
        updateRequest.setCountryCode(request.getCountryCode());
        updateRequest.setPhoneNumber(request.getPhoneNumber());
        updateRequest.setAddress(request.getAddress());

        Customer updated = customerService.updateCustomer(user.getCustomer().getId(), updateRequest);

        user.setFullNames(request.getFullNames());
        user.setEmail(request.getEmail());
        user.setCountryCode(request.getCountryCode() != null
                ? request.getCountryCode() : user.getCountryCode());
        user.setPhoneNumber(request.getPhoneNumber());
        userRepository.save(user);

        return updated;
    }

    @Transactional
    public User updateMyAccount(String email, CustomerAccountUpdateRequest request) {
        User user = getMyAccount(email);
        if (user.getRole() != Role.ROLE_CUSTOMER) {
            throw new BusinessRuleException("Only customer accounts can be updated here");
        }

        if (request.getFullNames() != null) {
            user.setFullNames(request.getFullNames());
        }
        if (request.getCountryCode() != null) {
            user.setCountryCode(request.getCountryCode());
        }
        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        return userRepository.save(user);
    }
}
