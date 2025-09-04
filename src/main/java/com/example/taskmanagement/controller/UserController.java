package com.example.taskmanagement.controller;

import com.example.taskmanagement.response.UserProfileResponse;
import com.example.taskmanagement.dto.CreateUserRequest;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.service.UserService;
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
import java.util.Set;
import java.util.UUID;
import java.util.Map;

@Tag(name = "Users", description = "User management endpoints (Admin only)")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    @GetMapping("/me")
    @Operation(summary = "Get current user info", description = "Returns the current user's details, roles, and permissions.")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CustomResponse<Map<String, Object>>> getCurrentUserInfo(org.springframework.security.core.Authentication authentication) {
        com.example.taskmanagement.security.UserPrincipal principal = (com.example.taskmanagement.security.UserPrincipal) authentication.getPrincipal();
        String userId = principal.getUserId();
        java.util.UUID uuid = java.util.UUID.fromString(userId);
        CustomResponse<User> userResponse = userService.getUserById(uuid);
        User user = userResponse.getData();
        Set<com.example.taskmanagement.entity.Role> roles = user != null ? user.getRoles() : java.util.Collections.emptySet();
        Set<com.example.taskmanagement.entity.Permission> permissions = roles.stream()
            .flatMap(role -> role.getPermissions().stream())
            .collect(java.util.stream.Collectors.toSet());

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("user", user);
        result.put("roles", roles);
        result.put("permissions", permissions);

        return ResponseEntity.ok(CustomResponse.success(
            result,
            "Current user info retrieved successfully",
            org.springframework.http.HttpStatus.OK,
            "USER-ME-SUCCESS"
        ));
    }

    @GetMapping("/profile")
    public ResponseEntity<CustomResponse<UserProfileResponse>> getProfile(@RequestParam String username) {
        CustomResponse<UserProfileResponse> response = userService.getProfile(username);
        return ResponseEntity.status(response.getStatus()).body(response);
    }
    private final UserService userService;

    @Operation(summary = "Get all users", description = "Retrieves a paginated list of all users. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping
    public ResponseEntity<CustomResponse<Page<User>>> getAllUsers(
            @Parameter(description = "Page number (0-based)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page", example = "20") @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        CustomResponse<Page<User>> response = userService.getAllUsers(pageable);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Create user", description = "Creates a new user. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<CustomResponse<User>> createUser(
            @Valid @RequestBody CreateUserRequest request) {
        CustomResponse<User> response = userService.createUser(request);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Get user by ID", description = "Retrieves a user by their ID. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<CustomResponse<User>> getUserById(
            @Parameter(description = "User ID", required = true) @PathVariable UUID id) {
        CustomResponse<User> response = userService.getUserById(id);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Update user", description = "Updates a user's information. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<CustomResponse<User>> updateUser(
            @Parameter(description = "User ID", required = true) @PathVariable UUID id,
            @Valid @RequestBody User user) {
        CustomResponse<User> response = userService.updateUser(id, user);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Delete user", description = "Deletes a user by ID. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<CustomResponse<Void>> deleteUser(
            @Parameter(description = "User ID", required = true) @PathVariable UUID id) {
        CustomResponse<Void> response = userService.deleteUser(id);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(summary = "Update user roles", description = "Updates a user's roles. Requires ADMIN role.")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}/roles")
    public ResponseEntity<CustomResponse<User>> updateUserRoles(
            @Parameter(description = "User ID", required = true) @PathVariable UUID id,
            @Valid @RequestBody Set<String> roleNames) {
        CustomResponse<User> response = userService.updateUserRoles(id, roleNames);
        return ResponseEntity.status(response.getStatus()).body(response);
    }
}
