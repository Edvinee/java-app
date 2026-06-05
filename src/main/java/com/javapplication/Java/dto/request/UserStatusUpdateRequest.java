package com.javapplication.Java.dto.request;

import com.javapplication.Java.enums.AccountStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** Admin request to activate or deactivate a user account. */
@Data
public class UserStatusUpdateRequest {
    @NotNull(message = "Status is required (ACTIVE or INACTIVE)")
    private AccountStatus status;
}
