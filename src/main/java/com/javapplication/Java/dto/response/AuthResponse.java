package com.javapplication.Java.dto.response;

import com.javapplication.Java.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * JWT authentication response with user identity and role.
 */
@Data
@Builder
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String email;
    private String fullNames;
    private Role role;
}
