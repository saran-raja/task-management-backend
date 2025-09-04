package com.example.taskmanagement.controller;

import com.example.taskmanagement.request.LoginRequest;
import com.example.taskmanagement.request.RegisterRequest;
import com.example.taskmanagement.response.AuthResponse;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Authentication", description = "Authentication endpoints")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;

    @Operation(
        summary = "Register a new user",
        description = "Creates a new user account with the provided details. No email verification required.",
        responses = {
            @ApiResponse(responseCode = "200", description = "User registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input or username/email already exists")
        }
    )
    @PostMapping("/register")
    public ResponseEntity<CustomResponse<Void>> register(@Valid @RequestBody RegisterRequest request) {
        CustomResponse<Void> response = userService.register(request);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<CustomResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        CustomResponse<AuthResponse> response = userService.login(request);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(
        summary = "Refresh access token",
        description = "Refreshes the access token using a valid refresh token"
    )
    @PostMapping("/refresh")
    public ResponseEntity<CustomResponse<AuthResponse>> refresh(@RequestParam String refreshToken) {
        CustomResponse<AuthResponse> response = userService.refreshToken(refreshToken);
        return ResponseEntity.status(response.getStatus()).body(response);
    }


}
