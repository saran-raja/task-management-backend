package com.example.taskmanagement.request;

import com.example.taskmanagement.entity.enums.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Request DTO for creating or updating a project.
 */
@Data
public class ProjectRequest {
    @NotBlank(message = "Project name is required")
    private String name;
    
    private String description;
    
    private ProjectStatus status;
    
    private Instant startDate;
    
    private Instant endDate;
    
    private Set<UUID> teamMembers;
}
