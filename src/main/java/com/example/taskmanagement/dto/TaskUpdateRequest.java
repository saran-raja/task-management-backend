package com.example.taskmanagement.dto;

import com.example.taskmanagement.entity.Task;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskUpdateRequest {
    private String title;
    private String description;
    private Task.Status status;
    private Task.Priority priority;
    private Instant dueDate;
    private Double estimatedHours;
    private Double actualHours;
    
    // Single assignee for backward compatibility
    private UUID assignedTo;
    private UUID assigneeId;
    
    // Multiple assignees support
    private List<String> assignees;
    
    private UUID projectId;
    private Set<String> tags;
    private Set<String> attachments;
    
    // Template fields
    private Boolean isTemplate;
    private String templateName;
    private String templateDescription;
    
    // Recurring task fields
    private Boolean isRecurring;
    private String recurrencePattern;
    private Integer recurrenceInterval;
    private Instant recurrenceEndDate;
}
