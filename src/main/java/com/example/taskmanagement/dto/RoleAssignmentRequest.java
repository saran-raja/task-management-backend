package com.example.taskmanagement.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Set;
import java.util.UUID;

@Data
public class RoleAssignmentRequest {
    @NotNull(message = "User ID is required")
    private UUID userId;
    
    @NotEmpty(message = "At least one role ID is required")
    private Set<UUID> roleIds;
}
