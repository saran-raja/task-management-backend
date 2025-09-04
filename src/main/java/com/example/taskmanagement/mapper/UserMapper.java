package com.example.taskmanagement.mapper;

import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.request.RegisterRequest;
import com.example.taskmanagement.response.UserResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Mapper for converting between User entities and DTOs.
 */
@Component
public class UserMapper {
    
    private final PasswordEncoder passwordEncoder;

    public UserMapper(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Converts a RegisterRequest to a User entity.
     */
    public User toEntity(RegisterRequest request) {
        User user = new User();
        user.setEmail(request.getEmail());
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setStatus(User.AccountStatus.ACTIVE);
        return user;
    }

    /**
     * Converts a User entity to a UserResponse DTO.
     */
    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }
        
        return UserResponse.builder()
                .id(user.getGuuid().toString())
                .guuid(user.getGuuid().toString())
                .email(user.getEmail())
                .username(user.getUsername())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .avatarUrl(user.getAvatarUrl())
                .status(user.getStatus().name())
                .createdDate(user.getCreatedDate())
                .lastModifiedDate(user.getModifiedDate())
                .lastLogin(user.getLastLogin())
                .roles(user.getRoles().stream()
                        .map(role -> role.getName())  // Role class has a 'name' field, not an enum
                        .collect(Collectors.toSet()))
                .build();
    }

    /**
     * Updates a User entity from a RegisterRequest.
     */
    public void updateEntityFromRequest(RegisterRequest request, User user) {
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getUsername() != null) {
            user.setUsername(request.getUsername());
        }
        if (request.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        // modifiedDate is automatically updated by @UpdateTimestamp in BaseEntity
    }
}
