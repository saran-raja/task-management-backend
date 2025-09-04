package com.example.taskmanagement.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class TaskCommentRequest {
    @NotNull(message = "Task ID is required")
    private UUID taskId;
    
    @NotBlank(message = "Comment content cannot be empty")
    private String content;
}
