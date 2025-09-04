package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.entity.Role;
import com.example.taskmanagement.entity.Permission;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.dto.RoleRequest;
import com.example.taskmanagement.repository.RoleRepository;
import com.example.taskmanagement.repository.PermissionRepository;
import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.service.RoleService;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.constants.ApiConstants;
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
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;

    @Override
    public CustomResponse<Page<Role>> getAllRoles(Pageable pageable, String search, String status) {
        try {
            Page<Role> roles;
            
            if (search != null && !search.trim().isEmpty()) {
                roles = roleRepository.findByNameContainingIgnoreCase(search.trim(), pageable);
            } else {
                roles = roleRepository.findAll(pageable);
            }

            return CustomResponse.success(
                roles,
                "Roles retrieved successfully",
                HttpStatus.OK,
                "ROLE-LIST-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error retrieving roles", e);
            return CustomResponse.error(
                "Failed to retrieve roles: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"ROLE-ERR-001"}
            );
        }
    }

    @Override
    public CustomResponse<Role> getRoleById(UUID id) {
        try {
            Optional<Role> roleOpt = roleRepository.findById(id);
            if (roleOpt.isEmpty()) {
                return CustomResponse.error(
                    ApiConstants.ROLE_NOT_FOUND_M,
                    HttpStatus.NOT_FOUND,
                    new String[]{ApiConstants.ROLE_NOT_FOUND_C}
                );
            }

            return CustomResponse.success(
                roleOpt.get(),
                "Role retrieved successfully",
                HttpStatus.OK,
                "ROLE-GET-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error retrieving role by ID: {}", id, e);
            return CustomResponse.error(
                "Failed to retrieve role: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"ROLE-ERR-002"}
            );
        }
    }

    @Override
    @Transactional
    public CustomResponse<Role> createRole(RoleRequest roleRequest) {
        try {
            // Check if role name already exists
            if (roleRepository.findByName(roleRequest.getName()).isPresent()) {
                return CustomResponse.error(
                    "Role with name '" + roleRequest.getName() + "' already exists",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"ROLE-ERR-003"}
                );
            }

            // Convert permission IDs to Permission entities
            Set<Permission> permissions = new HashSet<>();
            if (roleRequest.getPermissions() != null && !roleRequest.getPermissions().isEmpty()) {
                for (String permissionId : roleRequest.getPermissions()) {
                    try {
                        UUID uuid = UUID.fromString(permissionId);
                        permissionRepository.findById(uuid).ifPresent(permissions::add);
                    } catch (IllegalArgumentException e) {
                        log.warn("Invalid UUID format for permission ID: {}", permissionId);
                        // If it's not a UUID, try to find by name or handle as needed
                        // For now, we'll skip invalid IDs
                    }
                }
            }

            // Create Role entity from RoleRequest
            Role role = Role.builder()
                .name(roleRequest.getName())
                .description(roleRequest.getDescription())
                .permissions(permissions)
                .build();

            Role savedRole = roleRepository.save(role);
            log.info("Created new role: {}", savedRole.getName());

            return CustomResponse.success(
                savedRole,
                "Role created successfully",
                HttpStatus.CREATED,
                "ROLE-CREATE-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error creating role", e);
            return CustomResponse.error(
                "Failed to create role: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"ROLE-ERR-004"}
            );
        }
    }

    @Override
    @Transactional
    public CustomResponse<Role> updateRole(UUID id, RoleRequest roleRequest) {
        try {
            Optional<Role> existingRoleOpt = roleRepository.findById(id);
            if (existingRoleOpt.isEmpty()) {
                return CustomResponse.error(
                    ApiConstants.ROLE_NOT_FOUND_M,
                    HttpStatus.NOT_FOUND,
                    new String[]{ApiConstants.ROLE_NOT_FOUND_C}
                );
            }

            Role existingRole = existingRoleOpt.get();
            
            // Check if new name conflicts with another role
            Optional<Role> conflictingRole = roleRepository.findByName(roleRequest.getName());
            if (conflictingRole.isPresent() && !conflictingRole.get().getId().equals(id)) {
                return CustomResponse.error(
                    "Role with name '" + roleRequest.getName() + "' already exists",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"ROLE-ERR-005"}
                );
            }

            // Convert permission IDs to Permission entities
            Set<Permission> permissions = new HashSet<>();
            if (roleRequest.getPermissions() != null && !roleRequest.getPermissions().isEmpty()) {
                for (String permissionId : roleRequest.getPermissions()) {
                    try {
                        UUID uuid = UUID.fromString(permissionId);
                        permissionRepository.findById(uuid).ifPresent(permissions::add);
                    } catch (IllegalArgumentException e) {
                        log.warn("Invalid UUID format for permission ID: {}", permissionId);
                        // If it's not a UUID, try to find by name or handle as needed
                        // For now, we'll skip invalid IDs
                    }
                }
            }

            existingRole.setName(roleRequest.getName());
            existingRole.setDescription(roleRequest.getDescription());
            existingRole.setPermissions(permissions);

            Role updatedRole = roleRepository.save(existingRole);
            log.info("Updated role: {}", updatedRole.getName());

            return CustomResponse.success(
                updatedRole,
                "Role updated successfully",
                HttpStatus.OK,
                "ROLE-UPDATE-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error updating role with ID: {}", id, e);
            return CustomResponse.error(
                "Failed to update role: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"ROLE-ERR-006"}
            );
        }
    }

    @Override
    @Transactional
    public CustomResponse<Void> deleteRole(UUID id) {
        try {
            Optional<Role> roleOpt = roleRepository.findById(id);
            if (roleOpt.isEmpty()) {
                return CustomResponse.error(
                    ApiConstants.ROLE_NOT_FOUND_M,
                    HttpStatus.NOT_FOUND,
                    new String[]{ApiConstants.ROLE_NOT_FOUND_C}
                );
            }

            Role role = roleOpt.get();
            
            // Check if role is assigned to any users
            List<User> usersWithRole = userRepository.findByRolesContaining(role);
            if (!usersWithRole.isEmpty()) {
                return CustomResponse.error(
                    "Cannot delete role '" + role.getName() + "' as it is assigned to " + usersWithRole.size() + " user(s)",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"ROLE-ERR-007"}
                );
            }

            roleRepository.delete(role);
            log.info("Deleted role: {}", role.getName());

            return CustomResponse.success(
                null,
                "Role deleted successfully",
                HttpStatus.OK,
                "ROLE-DELETE-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error deleting role with ID: {}", id, e);
            return CustomResponse.error(
                "Failed to delete role: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"ROLE-ERR-008"}
            );
        }
    }

    @Override
    public CustomResponse<Map<String, Object>> getAllPermissions() {
        try {
            List<Permission> permissions = permissionRepository.findAll();
            
            // Group permissions by category (using the new category field)
            Map<String, List<Permission>> categorizedPermissions = permissions.stream()
                .collect(Collectors.groupingBy(Permission::getCategory));

            // Create category display names
            Map<String, String> categoryNames = Map.of(
                "USERS", "User Management",
                "PROJECTS", "Project Management", 
                "TASKS", "Task Management",
                "TEAMS", "Team Management",
                "REPORTS", "Reports & Analytics",
                "NOTIFICATIONS", "Notification Management",
                "ADMIN", "Administration",
                "FILES", "File Management"
            );

            Map<String, Object> result = new HashMap<>();
            result.put("permissions", permissions);
            result.put("categories", categoryNames);
            result.put("categorizedPermissions", categorizedPermissions);

            return CustomResponse.success(
                result,
                "Permissions retrieved successfully",
                HttpStatus.OK,
                "PERMISSION-LIST-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error retrieving permissions", e);
            return CustomResponse.error(
                "Failed to retrieve permissions: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"PERMISSION-ERR-001"}
            );
        }
    }

    @Override
    public CustomResponse<Map<String, Object>> getRoleStats() {
        try {
            long totalRoles = roleRepository.count();
            long totalUsers = userRepository.count();
            
            // Count system roles (assuming ADMIN is a system role)
            long systemRoles = roleRepository.countByNameIn(Arrays.asList("ADMIN", "SYSTEM"));
            
            // Active roles (all roles are considered active for now)
            long activeRoles = totalRoles;

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalRoles", totalRoles);
            stats.put("activeRoles", activeRoles);
            stats.put("systemRoles", systemRoles);
            stats.put("totalUsers", totalUsers);

            return CustomResponse.success(
                stats,
                "Role statistics retrieved successfully",
                HttpStatus.OK,
                "ROLE-STATS-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error retrieving role statistics", e);
            return CustomResponse.error(
                "Failed to retrieve role statistics: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"ROLE-STATS-ERR-001"}
            );
        }
    }

    @Override
    @Transactional
    public CustomResponse<Role> updateRolePermissions(UUID id, Set<UUID> permissionIds) {
        try {
            Optional<Role> roleOpt = roleRepository.findById(id);
            if (roleOpt.isEmpty()) {
                return CustomResponse.error(
                    ApiConstants.ROLE_NOT_FOUND_M,
                    HttpStatus.NOT_FOUND,
                    new String[]{ApiConstants.ROLE_NOT_FOUND_C}
                );
            }

            Role role = roleOpt.get();
            
            // Get permissions by IDs
            Set<Permission> permissions = new HashSet<>();
            for (UUID permissionId : permissionIds) {
                Optional<Permission> permissionOpt = permissionRepository.findById(permissionId);
                if (permissionOpt.isPresent()) {
                    permissions.add(permissionOpt.get());
                } else {
                    log.warn("Permission with ID {} not found", permissionId);
                }
            }

            role.setPermissions(permissions);
            Role updatedRole = roleRepository.save(role);
            log.info("Updated permissions for role: {}", updatedRole.getName());

            return CustomResponse.success(
                updatedRole,
                "Role permissions updated successfully",
                HttpStatus.OK,
                "ROLE-PERMISSIONS-UPDATE-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error updating role permissions for role ID: {}", id, e);
            return CustomResponse.error(
                "Failed to update role permissions: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"ROLE-PERMISSIONS-ERR-001"}
            );
        }
    }

    @Override
    @Transactional
    public CustomResponse<Role> toggleRoleStatus(UUID id) {
        try {
            Optional<Role> roleOpt = roleRepository.findById(id);
            if (roleOpt.isEmpty()) {
                return CustomResponse.error(
                    "Role not found",
                    HttpStatus.NOT_FOUND,
                    new String[]{"ROLE-NOT-FOUND"}
                );
            }
            Role role = roleOpt.get();
            role.setActive(!role.isActive());
            Role updatedRole = roleRepository.save(role);
            return CustomResponse.success(
                updatedRole,
                "Role status toggled successfully",
                HttpStatus.OK,
                "ROLE-TOGGLE-STATUS-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error toggling role status for role ID: {}", id, e);
            return CustomResponse.error(
                "Failed to toggle role status: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"ROLE-TOGGLE-ERR-001"}
            );
        }
    }
}
