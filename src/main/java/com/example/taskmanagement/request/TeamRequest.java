package com.example.taskmanagement.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Set;
import java.util.UUID;

@Data
public class TeamRequest {
    @NotBlank(message = "Team name is required")
    private String name;
    
    private String description;
    private Set<UUID> members;
}
