package com.example.taskmanagement.dto;

import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.entity.TaskTemplate;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskTemplateRequest {
    
    @NotBlank(message = "Template name is required")
    private String name;
    
    private String description;
    
    @NotBlank(message = "Task title is required")
    private String title;
    
    private String taskDescription;
    
    private Task.Status defaultStatus;
    
    private Task.Priority defaultPriority;
    
    private Double estimatedHours;
    
    private Set<String> defaultTags;
    
    private UUID projectId;
    
    private TaskTemplate.TemplateCategory category;
    
    private Boolean isPublic;
    
    private Boolean isActive;
    
    private UUID parentTemplateId;
    
    private Set<CustomFieldRequest> customFields;
    
    private Set<SubTaskTemplateRequest> subTaskTemplates;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomFieldRequest {
        @NotBlank(message = "Field name is required")
        private String name;
        
        @NotBlank(message = "Field type is required")
        private String type;
        
        private String defaultValue;
        
        private Boolean required;
        
        private String options;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubTaskTemplateRequest {
        @NotBlank(message = "Subtask title is required")
        private String title;
        
        private String taskDescription;
        
        private Task.Status defaultStatus;
        
        private Task.Priority defaultPriority;
        
        private Double estimatedHours;
        
        private Set<String> defaultTags;
        
        private Set<CustomFieldRequest> customFields;
    }
}
