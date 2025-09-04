package com.example.taskmanagement.service;

import com.example.taskmanagement.response.UserProfileResponse;
import com.example.taskmanagement.dto.CreateUserRequest;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.request.LoginRequest;
import com.example.taskmanagement.request.RegisterRequest;
import com.example.taskmanagement.response.AuthResponse;
import com.example.taskmanagement.response.CustomResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Set;
import java.util.UUID;

public interface UserService {
    User findById(String id);
    // User profile methods
    CustomResponse<UserProfileResponse> getProfile(String username);
    CustomResponse<User> updateProfile(String username, User updateRequest);
    CustomResponse<Void> changePassword(String username, String oldPassword, String newPassword);
    CustomResponse<Void> initiatePasswordReset(String email);
    
    // Authentication methods
    CustomResponse<Void> register(RegisterRequest request);
    CustomResponse<AuthResponse> login(LoginRequest request);
    CustomResponse<AuthResponse> refreshToken(String refreshToken);
    
    // Admin methods
    CustomResponse<Page<User>> getAllUsers(Pageable pageable);
    CustomResponse<User> createUser(CreateUserRequest request);
    CustomResponse<User> getUserById(UUID id);
    CustomResponse<User> updateUser(UUID id, User user);
    CustomResponse<Void> deleteUser(UUID id);
    CustomResponse<User> updateUserRoles(UUID id, Set<String> roleNames);
}
