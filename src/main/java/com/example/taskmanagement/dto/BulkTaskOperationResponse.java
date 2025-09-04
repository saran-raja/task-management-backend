package com.example.taskmanagement.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkTaskOperationResponse {
    
    private int totalRequested;
    private int successCount;
    private int failureCount;
    private List<UUID> successfulTaskIds;
    private List<TaskOperationError> errors;
    private String summary;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TaskOperationError {
        private UUID taskId;
        private String error;
        private String reason;
    }
}
