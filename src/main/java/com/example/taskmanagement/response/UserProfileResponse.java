package com.example.taskmanagement.response;

import com.example.taskmanagement.entity.Role;
import com.example.taskmanagement.entity.Permission;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileResponse {
    private UUID id;
    private String email;
    private String username;
    private Set<Role> roles;
    private Set<Permission> permissions;
}
