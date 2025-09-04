package com.example.taskmanagement.controller;

import com.example.taskmanagement.entity.Permission;
import com.example.taskmanagement.dto.PermissionRequest;
import com.example.taskmanagement.service.PermissionService;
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

@Tag(name = "Permissions", description = "Permission management endpoints (Admin only)")
@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    @Operation(summary = "Get all permissions", description = "Retrieves a paginated list of all permissions. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping
    public ResponseEntity<CustomResponse<Page<Permission>>> getAllPermissions(
            @Parameter(description = "Page number (0-based)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page", example = "10") @RequestParam(defaultValue = "10") int limit,
            @Parameter(description = "Search term") @RequestParam(required = false) String search,
            @Parameter(description = "Category filter") @RequestParam(required = false) String category) {
        Pageable pageable = PageRequest.of(page, limit);
        CustomResponse<Page<Permission>> response = permissionService.getAllPermissions(pageable, search, category);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Get permission by ID", description = "Retrieves a permission by its ID. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<CustomResponse<Permission>> getPermissionById(
            @Parameter(description = "Permission ID", required = true) @PathVariable UUID id) {
        CustomResponse<Permission> response = permissionService.getPermissionById(id);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Create permission", description = "Creates a new permission. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<CustomResponse<Permission>> createPermission(
            @Valid @RequestBody PermissionRequest permissionRequest) {
        CustomResponse<Permission> response = permissionService.createPermission(permissionRequest);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Update permission", description = "Updates a permission's information. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<CustomResponse<Permission>> updatePermission(
            @Parameter(description = "Permission ID", required = true) @PathVariable UUID id,
            @Valid @RequestBody PermissionRequest permissionRequest) {
        CustomResponse<Permission> response = permissionService.updatePermission(id, permissionRequest);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Delete permission", description = "Deletes a permission by ID. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<CustomResponse<Void>> deletePermission(
            @Parameter(description = "Permission ID", required = true) @PathVariable UUID id) {
        CustomResponse<Void> response = permissionService.deletePermission(id);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Get permissions by category", description = "Retrieves permissions grouped by category. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/categories")
    public ResponseEntity<CustomResponse<Map<String, Object>>> getPermissionsByCategory() {
        CustomResponse<Map<String, Object>> response = permissionService.getPermissionsByCategory();
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Get permission statistics", description = "Retrieves permission usage statistics. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/stats")
    public ResponseEntity<CustomResponse<Map<String, Object>>> getPermissionStats() {
        CustomResponse<Map<String, Object>> response = permissionService.getPermissionStats();
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Get permissions by resource", description = "Retrieves permissions filtered by resource type. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/resources/{resource}")
    public ResponseEntity<CustomResponse<Page<Permission>>> getPermissionsByResource(
            @Parameter(description = "Resource type", required = true) @PathVariable String resource,
            @Parameter(description = "Page number (0-based)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page", example = "10") @RequestParam(defaultValue = "10") int limit) {
        Pageable pageable = PageRequest.of(page, limit);
        CustomResponse<Page<Permission>> response = permissionService.getPermissionsByResource(resource, pageable);
        return ResponseEntity.status(response.getStatus()).body(response);
    }
}
