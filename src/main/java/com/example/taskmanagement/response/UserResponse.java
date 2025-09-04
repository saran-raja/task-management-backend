package com.example.taskmanagement.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Set;

/**
 * User response DTO that includes fields from BaseEntity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private String id;
    private String guuid;
    private String email;
    private String username;
    private String firstName;
    private String lastName;
    private String avatarUrl;
    private Set<String> roles;
    private String status;
    private Instant lastLogin;
    private Instant createdDate;
    private Instant lastModifiedDate;
}
