package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.response.UserProfileResponse;
import com.example.taskmanagement.dto.CreateUserRequest;
import com.example.taskmanagement.entity.Permission;

import com.example.taskmanagement.constants.ApiConstants;
import com.example.taskmanagement.entity.Role;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.exception.AuthException;
import com.example.taskmanagement.exception.ResourceNotFoundException;
import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.repository.RoleRepository;
import com.example.taskmanagement.request.RegisterRequest;
import com.example.taskmanagement.request.LoginRequest;
import com.example.taskmanagement.response.AuthResponse;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.service.UserService;
import com.example.taskmanagement.utility.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    @Override
    public User findById(String id) {
        try {
            UUID uuid = UUID.fromString(id);
            return userRepository.findById(uuid).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final Map<String, Integer> loginAttempts = new ConcurrentHashMap<>();
    private final Map<String, Instant> lockoutExpiry = new ConcurrentHashMap<>();

    @Override
    public CustomResponse<UserProfileResponse> getProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AuthException("User not found"));
        // Collect permissions from all roles
        Set<Role> roles = user.getRoles();
        Set<Permission> permissions = roles.stream()
                .flatMap(role -> role.getPermissions().stream())
                .collect(Collectors.toSet());
        UserProfileResponse profile = UserProfileResponse.builder()
                .id(user.getGuuid())
                .email(user.getEmail())
                .username(user.getUsername())
                .roles(roles)
                .permissions(permissions)
                .build();
        return CustomResponse.success(
                profile,
                "User profile retrieved successfully",
                HttpStatus.OK);
    }

    @Override
    @Transactional
    public CustomResponse<User> updateProfile(String username, User updateRequest) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AuthException("User not found"));
        user.setFirstName(updateRequest.getFirstName());
        user.setLastName(updateRequest.getLastName());
        user.setAvatarUrl(updateRequest.getAvatarUrl());
        // modifiedDate is automatically updated by @UpdateTimestamp in BaseEntity
        User updatedUser = userRepository.save(user);

        return CustomResponse.success(
                updatedUser,
                "Profile updated successfully",
                HttpStatus.OK);
    }

    @Override
    @Transactional
    public CustomResponse<Void> changePassword(String username, String oldPassword, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AuthException("User not found"));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new AuthException("Old password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return CustomResponse.success(
                null,
                "Password changed successfully",
                HttpStatus.OK);
    }

    @Override
    public CustomResponse<Void> initiatePasswordReset(String email) {
        return CustomResponse.success(
                null,
                ApiConstants.USER_PASSWORD_RESET_INITIATED_M,
                HttpStatus.OK,
                ApiConstants.USER_PASSWORD_RESET_INITIATED_C);
    }

    @Override
    @Transactional
    public CustomResponse<Page<User>> getAllUsers(Pageable pageable) {
        Page<User> users = userRepository.findAll(pageable);
        return CustomResponse.success(
            users,
            "Users retrieved successfully",
            HttpStatus.OK,
            "USER-LIST-SUCCESS"
        );
    }

    @Override
    @Transactional
    public CustomResponse<User> createUser(CreateUserRequest request) {
        try {
            // Check if email already exists
            if (userRepository.existsByEmail(request.getEmail())) {
                return CustomResponse.error(
                    "Email already exists",
                    HttpStatus.CONFLICT,
                    new String[] { "USER-EMAIL-EXISTS" }
                );
            }
            
            // Check if username already exists
            if (userRepository.existsByUsername(request.getUsername())) {
                return CustomResponse.error(
                    "Username already exists",
                    HttpStatus.CONFLICT,
                    new String[] { "USER-USERNAME-EXISTS" }
                );
            }

            // Create new user from request
            User user = new User();
            user.setEmail(request.getEmail());
            user.setUsername(request.getUsername());
            
            // Split name into firstName and lastName
            String fullName = request.getName();
            String[] nameParts = fullName.trim().split("\\s+", 2);
            user.setFirstName(nameParts[0]);
            user.setLastName(nameParts.length > 1 ? nameParts[1] : "");
            
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setStatus(request.getActive() ? User.AccountStatus.ACTIVE : User.AccountStatus.SUSPENDED);
            
            // Find and assign role
            String roleName = request.getRole() != null ? request.getRole() : "TEAM_MEMBER";
            Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));
            user.setRoles(Set.of(role));
            
            User savedUser = userRepository.save(user);
            return CustomResponse.success(
                savedUser,
                "User created successfully",
                HttpStatus.CREATED,
                "USER-CREATE-SUCCESS"
            );
        } catch (Exception e) {
            log.error("Error creating user: ", e);
            return CustomResponse.error(
                "Failed to create user: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[] { "USER-CREATE-ERROR" }
            );
        }
    }

    @Override
    @Transactional
    public CustomResponse<User> getUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return CustomResponse.success(
            user,
            "User retrieved successfully",
            HttpStatus.OK,
            "USER-GET-SUCCESS"
        );
    }

    @Override
    @Transactional
    public CustomResponse<User> updateUser(UUID id, User userDetails) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        
        user.setEmail(userDetails.getEmail());
        user.setUsername(userDetails.getUsername());
        user.setFirstName(userDetails.getFirstName());
        user.setLastName(userDetails.getLastName());
        user.setStatus(userDetails.getStatus());
        
        User updatedUser = userRepository.save(user);
        return CustomResponse.success(
            updatedUser,
            "User updated successfully",
            HttpStatus.OK,
            "USER-UPDATE-SUCCESS"
        );
    }

    @Override
    @Transactional
    public CustomResponse<Void> deleteUser(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        userRepository.delete(user);
        return CustomResponse.success(
            null,
            "User deleted successfully",
            HttpStatus.NO_CONTENT,
            "USER-DELETE-SUCCESS"
        );
    }

    @Override
    @Transactional
    public CustomResponse<User> updateUserRoles(UUID id, Set<String> roleNames) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
                
        Set<Role> roles = roleRepository.findByNameIn(roleNames);
        if (roles.size() != roleNames.size()) {
            throw new ResourceNotFoundException("One or more roles not found");
        }
        
        user.setRoles(roles);
        User updatedUser = userRepository.save(user);
        return CustomResponse.success(
            updatedUser,
            "User roles updated successfully",
            HttpStatus.OK,
            "USER-ROLES-UPDATE-SUCCESS"
        );
    }

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCKOUT_DURATION = 15 * 60; // 15 min in seconds

    @Override
    @Transactional
    public CustomResponse<Void> register(RegisterRequest request) {
        try {
            if (userRepository.existsByEmail(request.getEmail())) {
                return CustomResponse.error(
                        ApiConstants.USER_EMAIL_EXISTS_M,
                        HttpStatus.CONFLICT,
                        new String[] { ApiConstants.USER_EMAIL_EXISTS_C });
            }
            if (userRepository.existsByUsername(request.getUsername())) {
                return CustomResponse.error(
                        "Username already in use",
                        HttpStatus.CONFLICT,
                        new String[] { "USER-ERR-003" });
            }

            User user = new User();
            user.setEmail(request.getEmail());
            user.setUsername(request.getUsername());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            user.setStatus(User.AccountStatus.ACTIVE);
            // createdDate and modifiedDate are automatically set by @CreationTimestamp and
            // @UpdateTimestamp

            // Assign TEAM_MEMBER role by default
            Role userRole = roleRepository.findByName("TEAM_MEMBER")
                    .orElseThrow(() -> new ResourceNotFoundException("TEAM_MEMBER role not found"));
            user.setRoles(Set.of(userRole));
            userRepository.save(user);

            return CustomResponse.success(
                    null,
                    ApiConstants.USER_CREATED_M,
                    HttpStatus.CREATED,
                    ApiConstants.USER_CREATED_C);
        } catch (Exception e) {
            return CustomResponse.error(
                    "Failed to register user: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    new String[] { "USER-ERR-004" });
        }
    }

    @Override
    public CustomResponse<AuthResponse> login(LoginRequest request) {
        String key = request.getUsernameOrEmail().toLowerCase();

        try {
            // Check if account is locked
            if (lockoutExpiry.containsKey(key) && lockoutExpiry.get(key).isAfter(Instant.now())) {
                return CustomResponse.<AuthResponse>error(
                        String.format(ApiConstants.AUTH_ACCOUNT_LOCKED_M,
                                Duration.between(Instant.now(), lockoutExpiry.get(key)).toMinutes() + 1),
                        HttpStatus.TOO_MANY_REQUESTS,
                        null,
                        new String[] { ApiConstants.AUTH_ACCOUNT_LOCKED_C });
            }

            // Find user by email or username
            Optional<User> userOpt = userRepository.findByEmail(request.getUsernameOrEmail());
            if (userOpt.isEmpty()) {
                userOpt = userRepository.findByUsername(request.getUsernameOrEmail());
            }

            if (userOpt.isEmpty() || !passwordEncoder.matches(request.getPassword(), userOpt.get().getPassword())) {
                incrementFailedAttempts(key);
                return CustomResponse.<AuthResponse>error(
                        ApiConstants.AUTH_INVALID_CREDENTIALS_M,
                        HttpStatus.UNAUTHORIZED,
                        null,
                        new String[] { ApiConstants.AUTH_INVALID_CREDENTIALS_C });
            }

            // Reset failed attempts on successful login
            resetFailedAttempts(key);

            User user = userOpt.get();
            user.setLastLogin(Instant.now());
            // Update last login time
            user.updateLastLogin();
            userRepository.save(user);

            // Convert user roles to authorities
            List<SimpleGrantedAuthority> authorities = user.getRoles().stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
                    .collect(Collectors.toList());
                    
            // Generate tokens with authorities and user ID
            String accessToken = jwtUtil.generateToken(user.getUsername(), user.getGuuid().toString(), authorities);
            String refreshToken = jwtUtil.generateRefreshToken(user.getUsername());

            AuthResponse authResponse = new AuthResponse(
                    accessToken,
                    refreshToken,
                    user.getUsername());

            return CustomResponse.success(
                    authResponse,
                    "Login successful",
                    HttpStatus.OK,
                    "AUTH-LOGIN-SUCCESS");
        } catch (Exception e) {
            return CustomResponse.<AuthResponse>error(
                    "Login failed: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    null,
                    new String[] { "AUTH-ERR-007" });
        }
    }

    @Override
    public CustomResponse<AuthResponse> refreshToken(String refreshToken) {
        try {
            // Validate refresh token
            if (!jwtUtil.validateToken(refreshToken)) {
                return CustomResponse.error(
                        ApiConstants.AUTH_TOKEN_INVALID_M,
                        HttpStatus.UNAUTHORIZED,
                        new String[] { ApiConstants.AUTH_TOKEN_INVALID_C });
            }

            // Get user from refresh token
            String userId = jwtUtil.getSubject(refreshToken);
            User user = userRepository.findById(UUID.fromString(userId))
                    .orElseThrow(() -> new AuthException("User not found"));

            // Convert user roles to authorities
            List<SimpleGrantedAuthority> authorities = user.getRoles().stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
                    .collect(Collectors.toList());
                    
            // Generate new tokens with authorities and user ID
            String accessToken = jwtUtil.generateToken(user.getUsername(), user.getGuuid().toString(), authorities);
            String newRefreshToken = jwtUtil.generateRefreshToken(user.getUsername());

            return CustomResponse.success(
                    new AuthResponse(
                        accessToken, 
                        newRefreshToken,
                        user.getUsername()
                    ),
                    "Token refreshed successfully",
                    HttpStatus.OK);

        } catch (AuthException e) {
            return CustomResponse.error(
                    e.getMessage(),
                    HttpStatus.UNAUTHORIZED,
                    new String[] { ApiConstants.AUTH_TOKEN_INVALID_C });
        } catch (Exception e) {
            return CustomResponse.error(
                    "Failed to refresh token: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    new String[] { "AUTH-ERR-008" });
        }
    }

    private void incrementFailedAttempts(String key) {
        int attempts = loginAttempts.getOrDefault(key, 0) + 1;
        loginAttempts.put(key, attempts);
        if (attempts >= MAX_FAILED_ATTEMPTS) {
            lockoutExpiry.put(key, Instant.now().plusSeconds(LOCKOUT_DURATION));
            loginAttempts.put(key, 0);
        }
    }

    private void resetFailedAttempts(String key) {
        loginAttempts.put(key, 0);
        lockoutExpiry.remove(key);
    }
}
