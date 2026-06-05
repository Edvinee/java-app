package com.javapplication.Java.dto.request;

import com.javapplication.Java.enums.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** Admin request to upgrade or revoke a user's role. */
@Data
public class UserRoleUpdateRequest {
    @NotNull(message = "Role is required")
    private Role role;
}
