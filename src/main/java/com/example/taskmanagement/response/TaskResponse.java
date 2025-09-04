package com.example.taskmanagement.response;

import com.example.taskmanagement.entity.Task;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
public class TaskResponse {
    private UUID id;
    private String title;
    private String description;
    private Task.Status status;
    private Task.Priority priority;
    private Instant dueDate;
    private Double estimatedHours;
    private Double actualHours;
    private UUID createdBy;
    private UUID assignedTo;

    // New fields for enriched user info
    private UserResponse createdByUser;
    private UserResponse assignedToUser;
    
    // Multiple assignees support
    private Set<UUID> assignees;
    private Set<UserResponse> assignedUsers;
    private UUID projectId;
    private Set<String> tags;
    private Set<String> attachments;
    private Boolean isTemplate;
    private String templateName;
    private String templateDescription;
    private Boolean isRecurring;
    private String recurrencePattern;
    private Integer recurrenceInterval;
    private Instant recurrenceEndDate;
    private Set<UUID> dependencyTaskIds;
    private UUID parentTaskId;
    private Set<TaskResponse> subTasks;
    private Instant createdAt;
    private Instant updatedAt;
}
