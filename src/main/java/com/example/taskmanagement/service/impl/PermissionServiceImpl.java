package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.entity.Permission;
import com.example.taskmanagement.dto.PermissionRequest;
import com.example.taskmanagement.repository.PermissionRepository;
import com.example.taskmanagement.service.PermissionService;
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
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;

    @Override
    public CustomResponse<Page<Permission>> getAllPermissions(Pageable pageable, String search, String category) {
        try {
            Page<Permission> permissions;
            
            if (search != null && !search.trim().isEmpty() && category != null && !category.trim().isEmpty()) {
                permissions = permissionRepository.findByNameContainingIgnoreCaseAndCategoryIgnoreCase(search, category, pageable);
            } else if (search != null && !search.trim().isEmpty()) {
                permissions = permissionRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(search, search, pageable);
            } else if (category != null && !category.trim().isEmpty()) {
                permissions = permissionRepository.findByCategoryIgnoreCase(category, pageable);
            } else {
                permissions = permissionRepository.findAll(pageable);
            }

            return CustomResponse.success(
                permissions,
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
    public CustomResponse<Permission> getPermissionById(UUID id) {
        try {
            Optional<Permission> permissionOpt = permissionRepository.findById(id);
            if (permissionOpt.isEmpty()) {
                return CustomResponse.error(
                    "Permission not found",
                    HttpStatus.NOT_FOUND,
                    new String[]{"PERMISSION-ERR-002"}
                );
            }

            return CustomResponse.success(
                permissionOpt.get(),
                "Permission retrieved successfully",
                HttpStatus.OK,
                "PERMISSION-GET-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error retrieving permission with ID: {}", id, e);
            return CustomResponse.error(
                "Failed to retrieve permission: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"PERMISSION-ERR-003"}
            );
        }
    }

    @Override
    public CustomResponse<Permission> createPermission(PermissionRequest permissionRequest) {
        try {
            // Check if permission with same name already exists
            if (permissionRepository.findByName(permissionRequest.getName()).isPresent()) {
                return CustomResponse.error(
                    "Permission with name '" + permissionRequest.getName() + "' already exists",
                    HttpStatus.CONFLICT,
                    new String[]{"PERMISSION-ERR-004"}
                );
            }

            Permission permission = Permission.builder()
                .name(permissionRequest.getName().toUpperCase())
                .description(permissionRequest.getDescription())
                .category(permissionRequest.getCategory().toUpperCase())
                .resource(permissionRequest.getResource().toUpperCase())
                .action(permissionRequest.getAction().toUpperCase())
                .build();

            Permission savedPermission = permissionRepository.save(permission);
            log.info("Created permission: {}", savedPermission.getName());

            return CustomResponse.success(
                savedPermission,
                "Permission created successfully",
                HttpStatus.CREATED,
                "PERMISSION-CREATE-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error creating permission", e);
            return CustomResponse.error(
                "Failed to create permission: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"PERMISSION-ERR-005"}
            );
        }
    }

    @Override
    public CustomResponse<Permission> updatePermission(UUID id, PermissionRequest permissionRequest) {
        try {
            Optional<Permission> permissionOpt = permissionRepository.findById(id);
            if (permissionOpt.isEmpty()) {
                return CustomResponse.error(
                    "Permission not found",
                    HttpStatus.NOT_FOUND,
                    new String[]{"PERMISSION-ERR-006"}
                );
            }

            Permission existingPermission = permissionOpt.get();
            
            // Check if another permission with the same name exists
            Optional<Permission> duplicatePermission = permissionRepository.findByName(permissionRequest.getName());
            if (duplicatePermission.isPresent() && !duplicatePermission.get().getId().equals(id)) {
                return CustomResponse.error(
                    "Permission with name '" + permissionRequest.getName() + "' already exists",
                    HttpStatus.CONFLICT,
                    new String[]{"PERMISSION-ERR-007"}
                );
            }

            existingPermission.setName(permissionRequest.getName().toUpperCase());
            existingPermission.setDescription(permissionRequest.getDescription());
            existingPermission.setCategory(permissionRequest.getCategory().toUpperCase());
            existingPermission.setResource(permissionRequest.getResource().toUpperCase());
            existingPermission.setAction(permissionRequest.getAction().toUpperCase());

            Permission updatedPermission = permissionRepository.save(existingPermission);
            log.info("Updated permission: {}", updatedPermission.getName());

            return CustomResponse.success(
                updatedPermission,
                "Permission updated successfully",
                HttpStatus.OK,
                "PERMISSION-UPDATE-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error updating permission with ID: {}", id, e);
            return CustomResponse.error(
                "Failed to update permission: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"PERMISSION-ERR-008"}
            );
        }
    }

    @Override
    public CustomResponse<Void> deletePermission(UUID id) {
        try {
            Optional<Permission> permissionOpt = permissionRepository.findById(id);
            if (permissionOpt.isEmpty()) {
                return CustomResponse.error(
                    "Permission not found",
                    HttpStatus.NOT_FOUND,
                    new String[]{"PERMISSION-ERR-009"}
                );
            }

            Permission permission = permissionOpt.get();
            
            // Check if permission is being used by any roles
            if (permission.getRoles() != null && !permission.getRoles().isEmpty()) {
                return CustomResponse.error(
                    "Cannot delete permission. It is currently assigned to " + permission.getRoles().size() + " role(s)",
                    HttpStatus.CONFLICT,
                    new String[]{"PERMISSION-ERR-010"}
                );
            }

            permissionRepository.deleteById(id);
            log.info("Deleted permission: {}", permission.getName());

            return CustomResponse.success(
                null,
                "Permission deleted successfully",
                HttpStatus.OK,
                "PERMISSION-DELETE-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error deleting permission with ID: {}", id, e);
            return CustomResponse.error(
                "Failed to delete permission: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"PERMISSION-ERR-011"}
            );
        }
    }

    @Override
    public CustomResponse<Map<String, Object>> getPermissionsByCategory() {
        try {
            List<Permission> permissions = permissionRepository.findAll();
            
            // Group permissions by category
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
                "Permissions by category retrieved successfully",
                HttpStatus.OK,
                "PERMISSION-CATEGORY-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error retrieving permissions by category", e);
            return CustomResponse.error(
                "Failed to retrieve permissions by category: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"PERMISSION-ERR-012"}
            );
        }
    }

    @Override
    public CustomResponse<Map<String, Object>> getPermissionStats() {
        try {
            long totalPermissions = permissionRepository.count();
            
            // Count permissions by category
            List<Permission> allPermissions = permissionRepository.findAll();
            Map<String, Long> permissionsByCategory = allPermissions.stream()
                .collect(Collectors.groupingBy(Permission::getCategory, Collectors.counting()));

            // Count permissions by resource
            Map<String, Long> permissionsByResource = allPermissions.stream()
                .collect(Collectors.groupingBy(Permission::getResource, Collectors.counting()));

            // Count permissions by action
            Map<String, Long> permissionsByAction = allPermissions.stream()
                .collect(Collectors.groupingBy(Permission::getAction, Collectors.counting()));

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalPermissions", totalPermissions);
            stats.put("permissionsByCategory", permissionsByCategory);
            stats.put("permissionsByResource", permissionsByResource);
            stats.put("permissionsByAction", permissionsByAction);

            return CustomResponse.success(
                stats,
                "Permission statistics retrieved successfully",
                HttpStatus.OK,
                "PERMISSION-STATS-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error retrieving permission statistics", e);
            return CustomResponse.error(
                "Failed to retrieve permission statistics: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"PERMISSION-ERR-013"}
            );
        }
    }

    @Override
    public CustomResponse<Page<Permission>> getPermissionsByResource(String resource, Pageable pageable) {
        try {
            Page<Permission> permissions = permissionRepository.findByResourceIgnoreCase(resource, pageable);

            return CustomResponse.success(
                permissions,
                "Permissions for resource '" + resource + "' retrieved successfully",
                HttpStatus.OK,
                "PERMISSION-RESOURCE-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error retrieving permissions for resource: {}", resource, e);
            return CustomResponse.error(
                "Failed to retrieve permissions for resource: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"PERMISSION-ERR-014"}
            );
        }
    }
}
