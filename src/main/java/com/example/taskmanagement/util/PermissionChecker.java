package com.example.taskmanagement.util;

import com.example.taskmanagement.entity.Role;
import com.example.taskmanagement.entity.Permission;
import com.example.taskmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PermissionChecker {

    private final UserRepository userRepository;

    /**
     * Check if a user has a specific permission
     */
    public boolean hasPermission(UUID userId, String permissionName) {
        return userRepository.findById(userId)
            .map(user -> user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .anyMatch(permission -> permission.getName().equals(permissionName)))
            .orElse(false);
    }

    /**
     * Check if a user has any of the specified permissions
     */
    public boolean hasAnyPermission(UUID userId, String... permissionNames) {
        Set<String> permissionSet = Set.of(permissionNames);
        return userRepository.findById(userId)
            .map(user -> user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .anyMatch(permission -> permissionSet.contains(permission.getName())))
            .orElse(false);
    }

    /**
     * Check if a user has all of the specified permissions
     */
    public boolean hasAllPermissions(UUID userId, String... permissionNames) {
        Set<String> requiredPermissions = Set.of(permissionNames);
        return userRepository.findById(userId)
            .map(user -> {
                Set<String> userPermissions = user.getRoles().stream()
                    .flatMap(role -> role.getPermissions().stream())
                    .map(Permission::getName)
                    .collect(Collectors.toSet());
                return userPermissions.containsAll(requiredPermissions);
            })
            .orElse(false);
    }

    /**
     * Get all permissions for a user
     */
    public Set<String> getUserPermissions(UUID userId) {
        return userRepository.findById(userId)
            .map(user -> user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getName)
                .collect(Collectors.toSet()))
            .orElse(Set.of());
    }

    /**
     * Check if a user has a specific role
     */
    public boolean hasRole(UUID userId, String roleName) {
        return userRepository.findById(userId)
            .map(user -> user.getRoles().stream()
                .anyMatch(role -> role.getName().equals(roleName)))
            .orElse(false);
    }

    /**
     * Check if a user has any of the specified roles
     */
    public boolean hasAnyRole(UUID userId, String... roleNames) {
        Set<String> roleSet = Set.of(roleNames);
        return userRepository.findById(userId)
            .map(user -> user.getRoles().stream()
                .anyMatch(role -> roleSet.contains(role.getName())))
            .orElse(false);
    }

    /**
     * Get all roles for a user
     */
    public Set<String> getUserRoles(UUID userId) {
        return userRepository.findById(userId)
            .map(user -> user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet()))
            .orElse(Set.of());
    }
}
