package com.example.taskmanagement.request;

import com.example.taskmanagement.entity.Task;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Data
public class TaskRequest {
    @NotBlank(message = "Title is required")
    private String title;
    
    private String description;
    private Task.Status status;
    private Task.Priority priority;
    private Instant dueDate;
    private Double estimatedHours;
    private UUID assignedTo;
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
}
