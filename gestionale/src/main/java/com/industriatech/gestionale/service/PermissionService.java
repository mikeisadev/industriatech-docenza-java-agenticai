package com.industriatech.gestionale.service;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.industriatech.gestionale.entity.User;
import com.industriatech.gestionale.entity.UserPermission;
import com.industriatech.gestionale.repository.UserPermissionRepository;
import com.industriatech.gestionale.repository.UserRepository;

@Service("permissionService")
public class PermissionService {

    private final UserRepository userRepository;
    private final UserPermissionRepository userPermissionRepository;

    public PermissionService(
            UserRepository userRepository,
            UserPermissionRepository userPermissionRepository) {
        this.userRepository = userRepository;
        this.userPermissionRepository = userPermissionRepository;
    }

    public boolean can(Authentication authentication, String resourceName, String actionName) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        User user = userRepository.findByEmailIgnoreCase(authentication.getName()).orElse(null);
        if (user == null || user.getAccountStatus() != User.AccountStatus.ACTIVE) {
            return false;
        }
        if (user.getRole() == User.Role.ADMIN) {
            return true;
        }

        try {
            UserPermission.Resource resource = UserPermission.Resource.valueOf(resourceName);
            UserPermission.Action action = UserPermission.Action.valueOf(actionName);
            if (resource == UserPermission.Resource.DIPENDENTE && action == UserPermission.Action.READ) {
                return true;
            }
            return userPermissionRepository.existsByUserIdAndResourceAndActionAndFieldNameIsNull(
                    user.getId(), resource, action);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    public boolean canReadEmployeeField(Authentication authentication, String fieldName) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        User user = userRepository.findByEmailIgnoreCase(authentication.getName()).orElse(null);
        if (user == null || user.getAccountStatus() != User.AccountStatus.ACTIVE) {
            return false;
        }
        if (user.getRole() == User.Role.ADMIN) {
            return true;
        }
        if ("nome".equals(fieldName) || "cognome".equals(fieldName)) {
            return true;
        }
        return userPermissionRepository.existsByUserIdAndResourceAndActionAndFieldName(
                user.getId(),
                UserPermission.Resource.DIPENDENTE,
                UserPermission.Action.READ,
                fieldName);
    }
}
