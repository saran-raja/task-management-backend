package com.example.taskmanagement.controller;

import com.example.taskmanagement.entity.Role;
import com.example.taskmanagement.dto.RoleRequest;
import com.example.taskmanagement.service.RoleService;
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
import java.util.Set;
import java.util.UUID;

@Tag(name = "Roles", description = "Role and permission management endpoints (Admin only)")
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @Operation(summary = "Get all roles", description = "Retrieves a paginated list of all roles. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping
    public ResponseEntity<CustomResponse<Page<Role>>> getAllRoles(
            @Parameter(description = "Page number (0-based)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page", example = "10") @RequestParam(defaultValue = "10") int limit,
            @Parameter(description = "Search term") @RequestParam(required = false) String search,
            @Parameter(description = "Status filter") @RequestParam(defaultValue = "all") String status) {
        Pageable pageable = PageRequest.of(page, limit);
        CustomResponse<Page<Role>> response = roleService.getAllRoles(pageable, search, status);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Get role by ID", description = "Retrieves a role by its ID. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<CustomResponse<Role>> getRoleById(
            @Parameter(description = "Role ID", required = true) @PathVariable UUID id) {
        CustomResponse<Role> response = roleService.getRoleById(id);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Create role", description = "Creates a new role. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<CustomResponse<Role>> createRole(
            @Valid @RequestBody RoleRequest roleRequest) {
        CustomResponse<Role> response = roleService.createRole(roleRequest);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Update role", description = "Updates a role's information. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<CustomResponse<Role>> updateRole(
            @Parameter(description = "Role ID", required = true) @PathVariable UUID id,
            @Valid @RequestBody RoleRequest roleRequest) {
        CustomResponse<Role> response = roleService.updateRole(id, roleRequest);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Delete role", description = "Deletes a role by ID. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<CustomResponse<Void>> deleteRole(
            @Parameter(description = "Role ID", required = true) @PathVariable UUID id) {
        CustomResponse<Void> response = roleService.deleteRole(id);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Get all permissions", description = "Retrieves all available permissions. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/permissions")
    public ResponseEntity<CustomResponse<Map<String, Object>>> getAllPermissions() {
        CustomResponse<Map<String, Object>> response = roleService.getAllPermissions();
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Get role statistics", description = "Retrieves role statistics. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/stats")
    public ResponseEntity<CustomResponse<Map<String, Object>>> getRoleStats() {
        CustomResponse<Map<String, Object>> response = roleService.getRoleStats();
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Update role permissions", description = "Updates a role's permissions. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}/permissions")
    public ResponseEntity<CustomResponse<Role>> updateRolePermissions(
            @Parameter(description = "Role ID", required = true) @PathVariable UUID id,
            @Valid @RequestBody Set<UUID> permissionIds) {
        CustomResponse<Role> response = roleService.updateRolePermissions(id, permissionIds);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Toggle role status", description = "Toggles a role's status (active/inactive). Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<CustomResponse<Role>> toggleRoleStatus(
            @Parameter(description = "Role ID", required = true) @PathVariable UUID id) {
        CustomResponse<Role> response = roleService.toggleRoleStatus(id);
        return ResponseEntity.status(response.getStatus()).body(response);
    }
}
