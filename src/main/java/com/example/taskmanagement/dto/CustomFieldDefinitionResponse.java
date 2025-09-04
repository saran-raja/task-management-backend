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
public class CustomFieldDefinitionResponse {
    
    private UUID id;
    private String name;
    private String fieldKey;
    private String description;
    private CustomFieldDefinition.FieldType fieldType;
    private String options;
    private String defaultValue;
    private Boolean required;
    private Boolean active;
    private CustomFieldDefinition.FieldScope scope;
    private UUID projectId;
    private String projectName;
    private UUID createdBy;
    private String createdByName;
    private Integer displayOrder;
    private Instant createdAt;
    private Instant updatedAt;
    private Long usageCount; // How many tasks use this field
}
