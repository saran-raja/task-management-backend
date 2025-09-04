package com.example.taskmanagement.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskCustomFieldValueRequest {
    
    @NotNull(message = "Task ID is required")
    private UUID taskId;
    
    private List<CustomFieldValue> customFieldValues;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomFieldValue {
        @NotNull(message = "Field definition ID is required")
        private UUID fieldDefinitionId;
        
        private String value;
    }
}
