package com.example.taskmanagement.controller;

import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.service.UserService;
import com.example.taskmanagement.utility.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Tag(name = "User Permissions", description = "User roles and permissions management")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class UserPermissionController {
    
    private final UserService userService;
    private final JwtUtil jwtUtil;

    @Operation(
        summary = "Get current user's roles and permissions",
        description = "Retrieves the roles and permissions for the currently authenticated user",
        responses = {
            @ApiResponse(responseCode = "200", description = "Roles and permissions retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "User not authenticated"),
            @ApiResponse(responseCode = "404", description = "User not found")
        }
    )
    @GetMapping("/me/permissions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CustomResponse<Map<String, Object>>> getCurrentUserPermissions(HttpServletRequest request) {
        try {
            // Extract user ID from JWT token
            String token = extractTokenFromRequest(request);
            if (token == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(CustomResponse.error(
                        "No authentication token provided",
                        HttpStatus.UNAUTHORIZED,
                        null,
                        new String[]{"AUTH-TOKEN-MISSING"}
                    ));
            }

            String userId = jwtUtil.getUserIdFromToken(token);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(CustomResponse.error(
                        "Invalid authentication token",
                        HttpStatus.UNAUTHORIZED,
                        null,
                        new String[]{"AUTH-TOKEN-INVALID"}
                    ));
            }

            // Get user with roles and permissions
            User user = userService.findById(userId);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(CustomResponse.error(
                        "User not found",
                        HttpStatus.NOT_FOUND,
                        null,
                        new String[]{"USER-NOT-FOUND"}
                    ));
            }

            // Collect role names
            Set<String> roleNames = user.getRoles().stream()
                    .map(role -> role.getName())
                    .collect(Collectors.toSet());

            // Collect all permissions from all roles
            Set<String> permissions = user.getRoles().stream()
                    .flatMap(role -> role.getPermissions().stream())
                    .map(permission -> permission.getName())
                    .collect(Collectors.toSet());

            // Prepare response data
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("userId", user.getGuuid().toString());
            responseData.put("username", user.getUsername());
            responseData.put("roles", roleNames);
            responseData.put("permissions", permissions);

            return ResponseEntity.ok(CustomResponse.success(
                responseData,
                "User permissions retrieved successfully",
                HttpStatus.OK,
                "USER-PERMISSIONS-SUCCESS"
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error(
                    "Failed to retrieve user permissions: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    null,
                    new String[]{"USER-PERMISSIONS-ERROR"}
                ));
        }
    }

    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
