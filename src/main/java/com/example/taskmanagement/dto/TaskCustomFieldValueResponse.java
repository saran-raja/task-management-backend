package com.example.taskmanagement.dto;

import com.example.taskmanagement.entity.CustomFieldDefinition;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskCustomFieldValueResponse {
    
    private UUID id;
    private UUID taskId;
    private UUID fieldDefinitionId;
    private String fieldName;
    private String fieldKey;
    private CustomFieldDefinition.FieldType fieldType;
    private String value;
    private String displayValue; // Formatted value for display
    private Instant createdAt;
    private Instant updatedAt;
}
