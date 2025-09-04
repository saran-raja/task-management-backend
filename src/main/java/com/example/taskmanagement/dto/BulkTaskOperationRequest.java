package com.example.taskmanagement.dto;

import com.example.taskmanagement.entity.Task;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkTaskOperationRequest {
    
    @NotEmpty(message = "Task IDs cannot be empty")
    private List<UUID> taskIds;
    
    @NotNull(message = "Operation type is required")
    private BulkOperationType operation;
    
    // Fields for update operations
    private Task.Status status;
    private Task.Priority priority;
    private UUID assignedTo;
    private Set<UUID> assignees;
    private UUID projectId;
    private Set<String> tags;
    private Instant dueDate;
    private Double estimatedHours;
    
    // For move operation
    private UUID targetProjectId;
    
    // For assignment operation
    private List<UUID> assigneeIds;
    
    public enum BulkOperationType {
        UPDATE_STATUS,
        UPDATE_PRIORITY,
        ASSIGN_TO,
        ADD_ASSIGNEES,
        REMOVE_ASSIGNEES,
        UPDATE_PROJECT,
        ADD_TAGS,
        REMOVE_TAGS,
        UPDATE_DUE_DATE,
        UPDATE_ESTIMATED_HOURS,
        DELETE,
        ARCHIVE,
        DUPLICATE,
        MOVE_TO_PROJECT
    }
}
