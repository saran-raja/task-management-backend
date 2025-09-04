package com.example.taskmanagement.controller;

import com.example.taskmanagement.request.LoginRequest;
import com.example.taskmanagement.request.RegisterRequest;
import com.example.taskmanagement.response.AuthResponse;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthController authController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
    }

    @Test
    void register_WithValidData_ReturnsSuccess() throws Exception {
        // Arrange
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("testuser");
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("Test@1234");
        registerRequest.setFirstName("Test");
        registerRequest.setLastName("User");

        when(userService.register(any(RegisterRequest.class)))
            .thenReturn(CustomResponse.<Void>builder()
                .success(true)
                .message("User registered successfully")
                .status(200)
                .build());

        // Act & Assert
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value("User registered successfully"));
    }

    @Test
    void login_WithValidCredentials_ReturnsTokens() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsernameOrEmail("testuser");
        loginRequest.setPassword("Test@1234");

        AuthResponse authResponse = AuthResponse.builder()
            .accessToken("jwtToken")
            .refreshToken("refreshToken")
            .build();

        when(userService.login(any(LoginRequest.class)))
            .thenReturn(CustomResponse.<AuthResponse>builder()
                .success(true)
                .data(authResponse)
                .message("Login successful")
                .status(200)
                .build());

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.accessToken").value("jwtToken"))
            .andExpect(jsonPath("$.data.refreshToken").value("refreshToken"));
    }

    @Test
    void refreshToken_WithValidToken_ReturnsNewTokens() throws Exception {
        // Arrange
        String refreshToken = "validRefreshToken";
        
        AuthResponse authResponse = AuthResponse.builder()
            .accessToken("newJwtToken")
            .refreshToken("newRefreshToken")
            .build();

        when(userService.refreshToken(anyString()))
            .thenReturn(CustomResponse.<AuthResponse>builder()
                .success(true)
                .data(authResponse)
                .message("Token refreshed successfully")
                .status(200)
                .build());

        // Act & Assert
        mockMvc.perform(post("/api/auth/refresh")
                .param("refreshToken", refreshToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.accessToken").value("newJwtToken"))
            .andExpect(jsonPath("$.data.refreshToken").value("newRefreshToken"));
    }
}
