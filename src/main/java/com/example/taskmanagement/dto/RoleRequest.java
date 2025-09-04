package com.example.taskmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Set;

@Data
public class RoleRequest {
    @NotBlank(message = "Role name is required")
    private String name;
    
    private String description;
    
    @NotNull(message = "Permissions are required")
    private Set<String> permissions;
}
