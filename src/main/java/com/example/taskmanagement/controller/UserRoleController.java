package com.example.taskmanagement.controller;

import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.dto.RoleAssignmentRequest;
import com.example.taskmanagement.dto.BulkRoleAssignmentRequest;
import com.example.taskmanagement.service.UserRoleService;
import com.example.taskmanagement.response.CustomResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;
import java.util.UUID;

@Tag(name = "User Roles", description = "User role assignment and management endpoints (Admin only)")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserRoleController {

    private final UserRoleService userRoleService;

    @Operation(summary = "Get user roles", description = "Retrieves roles assigned to a specific user. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/{userId}/roles")
    public ResponseEntity<CustomResponse<Map<String, Object>>> getUserRoles(
            @Parameter(description = "User ID", required = true) @PathVariable UUID userId) {
        CustomResponse<Map<String, Object>> response = userRoleService.getUserRoles(userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Assign roles to user", description = "Assigns roles to a user. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping("/{userId}/roles")
    public ResponseEntity<CustomResponse<User>> assignRolesToUser(
            @Parameter(description = "User ID", required = true) @PathVariable UUID userId,
            @Valid @RequestBody RoleAssignmentRequest roleAssignmentRequest) {
        roleAssignmentRequest.setUserId(userId);
        CustomResponse<User> response = userRoleService.assignRolesToUser(roleAssignmentRequest);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Remove roles from user", description = "Removes specific roles from a user. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @DeleteMapping("/{userId}/roles")
    public ResponseEntity<CustomResponse<User>> removeRolesFromUser(
            @Parameter(description = "User ID", required = true) @PathVariable UUID userId,
            @Valid @RequestBody RoleAssignmentRequest roleAssignmentRequest) {
        roleAssignmentRequest.setUserId(userId);
        CustomResponse<User> response = userRoleService.removeRolesFromUser(roleAssignmentRequest);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Replace user roles", description = "Replaces all user roles with new ones. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{userId}/roles")
    public ResponseEntity<CustomResponse<User>> replaceUserRoles(
            @Parameter(description = "User ID", required = true) @PathVariable UUID userId,
            @Valid @RequestBody RoleAssignmentRequest roleAssignmentRequest) {
        roleAssignmentRequest.setUserId(userId);
        CustomResponse<User> response = userRoleService.replaceUserRoles(roleAssignmentRequest);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Bulk role assignment", description = "Assigns roles to multiple users at once. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping("/bulk/roles")
    public ResponseEntity<CustomResponse<Map<String, Object>>> bulkRoleAssignment(
            @Valid @RequestBody BulkRoleAssignmentRequest bulkRequest) {
        CustomResponse<Map<String, Object>> response = userRoleService.bulkRoleAssignment(bulkRequest);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Get users by role", description = "Retrieves users assigned to a specific role. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/by-role/{roleId}")
    public ResponseEntity<CustomResponse<Page<User>>> getUsersByRole(
            @Parameter(description = "Role ID", required = true) @PathVariable UUID roleId,
            @Parameter(description = "Page number (0-based)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page", example = "10") @RequestParam(defaultValue = "10") int limit) {
        Pageable pageable = PageRequest.of(page, limit);
        CustomResponse<Page<User>> response = userRoleService.getUsersByRole(roleId, pageable);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Get role assignment statistics", description = "Retrieves role assignment statistics. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/roles/stats")
    public ResponseEntity<CustomResponse<Map<String, Object>>> getRoleAssignmentStats() {
        CustomResponse<Map<String, Object>> response = userRoleService.getRoleAssignmentStats();
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Get user permissions", description = "Retrieves effective permissions for a user (from all assigned roles). Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/{userId}/permissions")
    public ResponseEntity<CustomResponse<Map<String, Object>>> getUserPermissions(
            @Parameter(description = "User ID", required = true) @PathVariable UUID userId) {
        CustomResponse<Map<String, Object>> response = userRoleService.getUserPermissions(userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Check user permission", description = "Checks if a user has a specific permission. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/{userId}/permissions/{permissionName}/check")
    public ResponseEntity<CustomResponse<Map<String, Object>>> checkUserPermission(
            @Parameter(description = "User ID", required = true) @PathVariable UUID userId,
            @Parameter(description = "Permission name", required = true) @PathVariable String permissionName) {
        CustomResponse<Map<String, Object>> response = userRoleService.checkUserPermission(userId, permissionName);
        return ResponseEntity.status(response.getStatus()).body(response);
    }
}
