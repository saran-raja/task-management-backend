package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.entity.Role;
import com.example.taskmanagement.entity.Permission;
import com.example.taskmanagement.dto.RoleAssignmentRequest;
import com.example.taskmanagement.dto.BulkRoleAssignmentRequest;
import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.repository.RoleRepository;
import com.example.taskmanagement.service.UserRoleService;
import com.example.taskmanagement.response.CustomResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserRoleServiceImpl implements UserRoleService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Override
    public CustomResponse<Map<String, Object>> getUserRoles(UUID userId) {
        try {
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                return CustomResponse.error(
                    "User not found",
                    HttpStatus.NOT_FOUND,
                    new String[]{"USER-ROLE-ERR-001"}
                );
            }

            User user = userOpt.get();
            Set<Role> roles = user.getRoles();
            
            Map<String, Object> result = new HashMap<>();
            result.put("userId", userId);
            result.put("username", user.getUsername());
            result.put("roles", roles);
            result.put("roleCount", roles.size());

            return CustomResponse.success(
                result,
                "User roles retrieved successfully",
                HttpStatus.OK,
                "USER-ROLE-GET-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error retrieving user roles for user ID: {}", userId, e);
            return CustomResponse.error(
                "Failed to retrieve user roles: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"USER-ROLE-ERR-002"}
            );
        }
    }

    @Override
    public CustomResponse<User> assignRolesToUser(RoleAssignmentRequest roleAssignmentRequest) {
        try {
            Optional<User> userOpt = userRepository.findById(roleAssignmentRequest.getUserId());
            if (userOpt.isEmpty()) {
                return CustomResponse.error(
                    "User not found",
                    HttpStatus.NOT_FOUND,
                    new String[]{"USER-ROLE-ERR-003"}
                );
            }

            User user = userOpt.get();
            Set<Role> rolesToAdd = new HashSet<>();
            
            for (UUID roleId : roleAssignmentRequest.getRoleIds()) {
                Optional<Role> roleOpt = roleRepository.findById(roleId);
                if (roleOpt.isPresent()) {
                    rolesToAdd.add(roleOpt.get());
                } else {
                    log.warn("Role with ID {} not found, skipping", roleId);
                }
            }

            if (rolesToAdd.isEmpty()) {
                return CustomResponse.error(
                    "No valid roles found to assign",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"USER-ROLE-ERR-004"}
                );
            }

            Set<Role> currentRoles = user.getRoles();
            if (currentRoles == null) {
                currentRoles = new HashSet<>();
            }
            currentRoles.addAll(rolesToAdd);
            user.setRoles(currentRoles);

            User savedUser = userRepository.save(user);
            log.info("Assigned {} roles to user: {}", rolesToAdd.size(), user.getUsername());

            return CustomResponse.success(
                savedUser,
                "Roles assigned successfully",
                HttpStatus.OK,
                "USER-ROLE-ASSIGN-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error assigning roles to user", e);
            return CustomResponse.error(
                "Failed to assign roles: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"USER-ROLE-ERR-005"}
            );
        }
    }

    @Override
    public CustomResponse<User> removeRolesFromUser(RoleAssignmentRequest roleAssignmentRequest) {
        try {
            Optional<User> userOpt = userRepository.findById(roleAssignmentRequest.getUserId());
            if (userOpt.isEmpty()) {
                return CustomResponse.error(
                    "User not found",
                    HttpStatus.NOT_FOUND,
                    new String[]{"USER-ROLE-ERR-006"}
                );
            }

            User user = userOpt.get();
            Set<Role> currentRoles = user.getRoles();
            if (currentRoles == null) {
                currentRoles = new HashSet<>();
            }

            Set<UUID> roleIdsToRemove = roleAssignmentRequest.getRoleIds();
            currentRoles.removeIf(role -> roleIdsToRemove.contains(role.getId()));
            user.setRoles(currentRoles);

            User savedUser = userRepository.save(user);
            log.info("Removed {} roles from user: {}", roleIdsToRemove.size(), user.getUsername());

            return CustomResponse.success(
                savedUser,
                "Roles removed successfully",
                HttpStatus.OK,
                "USER-ROLE-REMOVE-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error removing roles from user", e);
            return CustomResponse.error(
                "Failed to remove roles: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"USER-ROLE-ERR-007"}
            );
        }
    }

    @Override
    public CustomResponse<User> replaceUserRoles(RoleAssignmentRequest roleAssignmentRequest) {
        try {
            Optional<User> userOpt = userRepository.findById(roleAssignmentRequest.getUserId());
            if (userOpt.isEmpty()) {
                return CustomResponse.error(
                    "User not found",
                    HttpStatus.NOT_FOUND,
                    new String[]{"USER-ROLE-ERR-008"}
                );
            }

            User user = userOpt.get();
            Set<Role> newRoles = new HashSet<>();
            
            for (UUID roleId : roleAssignmentRequest.getRoleIds()) {
                Optional<Role> roleOpt = roleRepository.findById(roleId);
                if (roleOpt.isPresent()) {
                    newRoles.add(roleOpt.get());
                } else {
                    log.warn("Role with ID {} not found, skipping", roleId);
                }
            }

            user.setRoles(newRoles);
            User savedUser = userRepository.save(user);
            log.info("Replaced roles for user: {} with {} new roles", user.getUsername(), newRoles.size());

            return CustomResponse.success(
                savedUser,
                "User roles replaced successfully",
                HttpStatus.OK,
                "USER-ROLE-REPLACE-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error replacing user roles", e);
            return CustomResponse.error(
                "Failed to replace user roles: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"USER-ROLE-ERR-009"}
            );
        }
    }

    @Override
    public CustomResponse<Map<String, Object>> bulkRoleAssignment(BulkRoleAssignmentRequest bulkRequest) {
        try {
            List<User> users = userRepository.findAllById(bulkRequest.getUserIds());
            if (users.isEmpty()) {
                return CustomResponse.error(
                    "No valid users found",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"USER-ROLE-ERR-010"}
                );
            }

            Set<Role> roles = new HashSet<>();
            for (UUID roleId : bulkRequest.getRoleIds()) {
                Optional<Role> roleOpt = roleRepository.findById(roleId);
                if (roleOpt.isPresent()) {
                    roles.add(roleOpt.get());
                }
            }

            if (roles.isEmpty()) {
                return CustomResponse.error(
                    "No valid roles found",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"USER-ROLE-ERR-011"}
                );
            }

            int processedUsers = 0;
            for (User user : users) {
                Set<Role> currentRoles = user.getRoles();
                if (currentRoles == null) {
                    currentRoles = new HashSet<>();
                }

                switch (bulkRequest.getOperation()) {
                    case ADD:
                        currentRoles.addAll(roles);
                        break;
                    case REMOVE:
                        currentRoles.removeAll(roles);
                        break;
                    case REPLACE:
                        currentRoles = new HashSet<>(roles);
                        break;
                }

                user.setRoles(currentRoles);
                userRepository.save(user);
                processedUsers++;
            }

            Map<String, Object> result = new HashMap<>();
            result.put("processedUsers", processedUsers);
            result.put("operation", bulkRequest.getOperation());
            result.put("rolesAffected", roles.size());

            log.info("Bulk role assignment completed: {} users processed", processedUsers);

            return CustomResponse.success(
                result,
                "Bulk role assignment completed successfully",
                HttpStatus.OK,
                "USER-ROLE-BULK-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error in bulk role assignment", e);
            return CustomResponse.error(
                "Failed to perform bulk role assignment: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"USER-ROLE-ERR-012"}
            );
        }
    }

    @Override
    public CustomResponse<Page<User>> getUsersByRole(UUID roleId, Pageable pageable) {
        try {
            Optional<Role> roleOpt = roleRepository.findById(roleId);
            if (roleOpt.isEmpty()) {
                return CustomResponse.error(
                    "Role not found",
                    HttpStatus.NOT_FOUND,
                    new String[]{"USER-ROLE-ERR-013"}
                );
            }

            Page<User> users = userRepository.findByRoles_Id(roleId, pageable);

            return CustomResponse.success(
                users,
                "Users with role retrieved successfully",
                HttpStatus.OK,
                "USER-ROLE-USERS-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error retrieving users by role ID: {}", roleId, e);
            return CustomResponse.error(
                "Failed to retrieve users by role: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"USER-ROLE-ERR-014"}
            );
        }
    }

    @Override
    public CustomResponse<Map<String, Object>> getRoleAssignmentStats() {
        try {
            long totalUsers = userRepository.count();
            long totalRoles = roleRepository.count();
            
            List<User> allUsers = userRepository.findAll();
            
            // Count users by role
            Map<String, Long> usersByRole = new HashMap<>();
            List<Role> allRoles = roleRepository.findAll();
            for (Role role : allRoles) {
                long userCount = allUsers.stream()
                    .mapToLong(user -> user.getRoles().contains(role) ? 1 : 0)
                    .sum();
                usersByRole.put(role.getName(), userCount);
            }

            // Count users without roles
            long usersWithoutRoles = allUsers.stream()
                .mapToLong(user -> (user.getRoles() == null || user.getRoles().isEmpty()) ? 1 : 0)
                .sum();

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalUsers", totalUsers);
            stats.put("totalRoles", totalRoles);
            stats.put("usersByRole", usersByRole);
            stats.put("usersWithoutRoles", usersWithoutRoles);

            return CustomResponse.success(
                stats,
                "Role assignment statistics retrieved successfully",
                HttpStatus.OK,
                "USER-ROLE-STATS-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error retrieving role assignment statistics", e);
            return CustomResponse.error(
                "Failed to retrieve role assignment statistics: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"USER-ROLE-ERR-015"}
            );
        }
    }

    @Override
    public CustomResponse<Map<String, Object>> getUserPermissions(UUID userId) {
        try {
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                return CustomResponse.error(
                    "User not found",
                    HttpStatus.NOT_FOUND,
                    new String[]{"USER-ROLE-ERR-016"}
                );
            }

            User user = userOpt.get();
            Set<Role> roles = user.getRoles();
            
            // Collect all permissions from all roles
            Set<Permission> allPermissions = roles.stream()
                .flatMap(role -> role.getPermissions().stream())
                .collect(Collectors.toSet());

            // Group permissions by category
            Map<String, List<Permission>> permissionsByCategory = allPermissions.stream()
                .collect(Collectors.groupingBy(Permission::getCategory));

            Map<String, Object> result = new HashMap<>();
            result.put("userId", userId);
            result.put("username", user.getUsername());
            result.put("totalPermissions", allPermissions.size());
            result.put("permissions", allPermissions);
            result.put("permissionsByCategory", permissionsByCategory);
            result.put("roles", roles);

            return CustomResponse.success(
                result,
                "User permissions retrieved successfully",
                HttpStatus.OK,
                "USER-PERMISSION-GET-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error retrieving user permissions for user ID: {}", userId, e);
            return CustomResponse.error(
                "Failed to retrieve user permissions: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"USER-ROLE-ERR-017"}
            );
        }
    }

    @Override
    public CustomResponse<Map<String, Object>> checkUserPermission(UUID userId, String permissionName) {
        try {
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                return CustomResponse.error(
                    "User not found",
                    HttpStatus.NOT_FOUND,
                    new String[]{"USER-ROLE-ERR-018"}
                );
            }

            User user = userOpt.get();
            Set<Role> roles = user.getRoles();
            
            // Check if user has the permission through any of their roles
            boolean hasPermission = roles.stream()
                .flatMap(role -> role.getPermissions().stream())
                .anyMatch(permission -> permission.getName().equals(permissionName));

            Map<String, Object> result = new HashMap<>();
            result.put("userId", userId);
            result.put("username", user.getUsername());
            result.put("permissionName", permissionName);
            result.put("hasPermission", hasPermission);

            return CustomResponse.success(
                result,
                "Permission check completed successfully",
                HttpStatus.OK,
                "USER-PERMISSION-CHECK-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error checking user permission for user ID: {} and permission: {}", userId, permissionName, e);
            return CustomResponse.error(
                "Failed to check user permission: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"USER-ROLE-ERR-019"}
            );
        }
    }
}
