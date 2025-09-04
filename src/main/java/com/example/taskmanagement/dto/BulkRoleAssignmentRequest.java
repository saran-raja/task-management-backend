package com.example.taskmanagement.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Set;
import java.util.UUID;

@Data
public class BulkRoleAssignmentRequest {
    @NotEmpty(message = "At least one user ID is required")
    private Set<UUID> userIds;
    
    @NotEmpty(message = "At least one role ID is required")
    private Set<UUID> roleIds;
    
    @NotNull(message = "Operation type is required")
    private OperationType operation;
    
    public enum OperationType {
        ADD, REMOVE, REPLACE
    }
}
