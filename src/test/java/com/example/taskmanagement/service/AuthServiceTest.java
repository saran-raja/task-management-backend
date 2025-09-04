package com.example.taskmanagement.service;

import com.example.taskmanagement.constants.ApiConstants;
import com.example.taskmanagement.entity.Role;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.repository.RoleRepository;
import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.request.RegisterRequest;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.service.impl.UserServiceImpl;
import com.example.taskmanagement.utility.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private UserServiceImpl userService;

    private RegisterRequest registerRequest;
    private User user;
    private Role teamMemberRole;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setUsername("testuser");
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("password");
        registerRequest.setFirstName("Test");
        registerRequest.setLastName("User");

        teamMemberRole = new Role();
        teamMemberRole.setName("TEAM_MEMBER");
        
        user = new User();
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setRoles(Set.of(teamMemberRole));
        user.setGuuid(UUID.randomUUID());
    }

    @Test
    void register_WithValidData_ReturnsSuccess() {
        // Arrange
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(roleRepository.findByName("TEAM_MEMBER")).thenReturn(Optional.of(teamMemberRole));
        when(userRepository.save(any(User.class))).thenReturn(user);

        // Act
        CustomResponse<Void> response = userService.register(registerRequest);

        // Assert
        assertTrue(response.isSuccess());
        assertEquals(ApiConstants.USER_CREATED_M, response.getMessage());
        assertEquals(HttpStatus.CREATED.value(), response.getStatus());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void register_WithExistingUsername_ReturnsError() {
        // Arrange
        when(userRepository.existsByUsername(anyString())).thenReturn(true);

        // Act
        CustomResponse<Void> response = userService.register(registerRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertEquals("Username already in use", response.getMessage());
        assertEquals(HttpStatus.CONFLICT.value(), response.getStatus());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void register_WithExistingEmail_ReturnsError() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        // Act
        CustomResponse<Void> response = userService.register(registerRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertEquals(ApiConstants.USER_EMAIL_EXISTS_M, response.getMessage());
        assertEquals(HttpStatus.CONFLICT.value(), response.getStatus());
        verify(userRepository, never()).save(any(User.class));
        verify(userRepository, never()).existsByUsername(anyString());
    }
}
