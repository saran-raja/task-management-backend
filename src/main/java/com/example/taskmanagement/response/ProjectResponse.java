package com.example.taskmanagement.response;

import com.example.taskmanagement.entity.enums.ProjectStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Response DTO for project data.
 */
@Data
@Builder
public class ProjectResponse {
    private UUID id;
    private String name;
    private String description;
    private ProjectStatus status;
    private Instant startDate;
    private Instant endDate;
    private UUID owner;
    private Set<UUID> teamMembers;
    private Instant createdAt;
    private Instant updatedAt;
}
