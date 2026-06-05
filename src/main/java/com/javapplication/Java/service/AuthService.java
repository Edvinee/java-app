package com.javapplication.Java.service;

import com.javapplication.Java.dto.request.CustomerRequest;
import com.javapplication.Java.dto.request.LoginRequest;
import com.javapplication.Java.dto.request.RegisterRequest;
import com.javapplication.Java.dto.request.ResendOtpRequest;
import com.javapplication.Java.dto.request.VerifyOtpRequest;
import com.javapplication.Java.dto.response.AuthResponse;
import com.javapplication.Java.dto.response.OtpResponse;
import com.javapplication.Java.entity.Customer;
import com.javapplication.Java.entity.User;
import com.javapplication.Java.enums.AccountStatus;
import com.javapplication.Java.enums.Role;
import com.javapplication.Java.exception.BusinessRuleException;
import com.javapplication.Java.exception.ResourceNotFoundException;
import com.javapplication.Java.repository.CustomerRepository;
import com.javapplication.Java.repository.UserRepository;
import com.javapplication.Java.security.JwtService;
import com.javapplication.Java.util.ValidationConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registration (any role), login with OTP, and JWT token issuance.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final CustomerService customerService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final com.javapplication.Java.security.CustomUserDetailsService userDetailsService;
    private final OtpService otpService;

    @Value("${otp.expiration-minutes:5}")
    private int otpExpirationMinutes;

    @Transactional
    public OtpResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("Email already registered");
        }

        Customer customer = resolveCustomerForRegistration(request);

        User user = User.builder()
                .fullNames(request.getFullNames())
                .email(request.getEmail())
                .countryCode(request.getCountryCode() != null
                        ? request.getCountryCode() : ValidationConstants.DEFAULT_COUNTRY_CODE)
                .phoneNumber(request.getPhoneNumber())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .status(AccountStatus.ACTIVE)
                .customer(customer)
                .build();

        userRepository.save(user);
        otpService.generateAndSendOtp(user.getEmail());

        return buildOtpResponse(user.getEmail(),
                "Account created. OTP sent to your email to complete registration.");
    }

    private Customer resolveCustomerForRegistration(RegisterRequest request) {
        if (request.getRole() != Role.ROLE_CUSTOMER) {
            if (request.getCustomerId() != null) {
                throw new BusinessRuleException("customerId is only allowed for ROLE_CUSTOMER");
            }
            return null;
        }

        if (request.getCustomerId() != null) {
            Customer existing = customerRepository.findById(request.getCustomerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
            if (userRepository.existsByCustomerId(request.getCustomerId())) {
                throw new BusinessRuleException(
                        "This customer already has a user account. Each customer can only have one login.");
            }
            return existing;
        }

        CustomerRequest profileRequest = new CustomerRequest();
        profileRequest.setFullNames(request.getFullNames());
        profileRequest.setNationalId(request.getNationalId());
        profileRequest.setEmail(request.getEmail());
        profileRequest.setCountryCode(request.getCountryCode());
        profileRequest.setPhoneNumber(request.getPhoneNumber());
        profileRequest.setAddress(request.getAddress());
        profileRequest.setStatus(AccountStatus.ACTIVE);

        return customerService.createCustomer(profileRequest);
    }

    /** Step 1: Validate password and send OTP to the user's registered email. */
    public OtpResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        otpService.generateAndSendOtp(request.getEmail());

        return buildOtpResponse(request.getEmail(), "OTP sent to your email. Verify to complete login.");
    }

    /** Step 2: Verify OTP and issue JWT token. */
    public AuthResponse verifyOtp(VerifyOtpRequest request) {
        otpService.verifyOtp(request.getEmail(), request.getOtp());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return buildAuthResponse(user);
    }

    /** Resend OTP to the user's registered email. */
    public OtpResponse resendOtp(ResendOtpRequest request) {
        if (!userRepository.existsByEmail(request.getEmail())) {
            throw new ResourceNotFoundException("User not found");
        }

        otpService.generateAndSendOtp(request.getEmail());
        return buildOtpResponse(request.getEmail(), "A new OTP has been sent to your email.");
    }

    private OtpResponse buildOtpResponse(String email, String message) {
        return OtpResponse.builder()
                .message(message)
                .email(otpService.maskEmail(email))
                .expiresInMinutes(otpExpirationMinutes)
                .build();
    }

    private AuthResponse buildAuthResponse(User user) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails);
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .fullNames(user.getFullNames())
                .role(user.getRole())
                .build();
    }
}
