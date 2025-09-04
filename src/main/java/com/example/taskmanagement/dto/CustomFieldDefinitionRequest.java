package com.example.taskmanagement.dto;

import com.example.taskmanagement.entity.CustomFieldDefinition;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomFieldDefinitionRequest {
    
    @NotBlank(message = "Field name is required")
    private String name;
    
    @NotBlank(message = "Field key is required")
    private String fieldKey;
    
    private String description;
    
    @NotNull(message = "Field type is required")
    private CustomFieldDefinition.FieldType fieldType;
    
    private String options; // JSON string for configuration
    
    private String defaultValue;
    
    private Boolean required;
    
    private Boolean active;
    
    private CustomFieldDefinition.FieldScope scope;
    
    private UUID projectId; // For project-specific fields
    
    private Integer displayOrder;
}
