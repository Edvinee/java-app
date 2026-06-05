package com.javapplication.Java.service;

import com.javapplication.Java.dto.request.UserRoleUpdateRequest;
import com.javapplication.Java.dto.request.UserStatusUpdateRequest;
import com.javapplication.Java.entity.User;
import com.javapplication.Java.enums.AccountStatus;
import com.javapplication.Java.enums.Role;
import com.javapplication.Java.exception.BusinessRuleException;
import com.javapplication.Java.exception.ResourceNotFoundException;
import com.javapplication.Java.repository.UserRepository;
import com.javapplication.Java.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Admin user management: list, view, manage roles, and activate/deactivate accounts.
 * Users are never physically deleted to preserve billing audit history.
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional
    public User updateUserRole(Long id, UserRoleUpdateRequest request) {
        User user = getUserById(id);
        if (user.getStatus() == AccountStatus.INACTIVE) {
            throw new BusinessRuleException("Cannot change role of an inactive user. Activate the account first.");
        }
        user.setRole(request.getRole());
        return userRepository.save(user);
    }

    @Transactional
    public User updateUserStatus(Long id, UserStatusUpdateRequest request) {
        User user = getUserById(id);

        String currentEmail = SecurityUtils.getCurrentUserEmail();
        if (currentEmail != null && currentEmail.equals(user.getEmail())
                && request.getStatus() == AccountStatus.INACTIVE) {
            throw new BusinessRuleException("You cannot deactivate your own account");
        }

        if (request.getStatus() == AccountStatus.INACTIVE
                && user.getRole() == Role.ROLE_ADMIN
                && user.getStatus() == AccountStatus.ACTIVE) {
            long activeAdminCount = userRepository.findAll().stream()
                    .filter(u -> u.getRole() == Role.ROLE_ADMIN && u.getStatus() == AccountStatus.ACTIVE)
                    .count();
            if (activeAdminCount <= 1) {
                throw new BusinessRuleException("Cannot deactivate the last active admin account");
            }
        }

        user.setStatus(request.getStatus());
        return userRepository.save(user);
    }
}
