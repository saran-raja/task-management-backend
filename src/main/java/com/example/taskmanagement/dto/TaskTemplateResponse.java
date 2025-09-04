package com.example.taskmanagement.dto;

import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.entity.TaskTemplate;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskTemplateResponse {
    
    private UUID id;
    private String name;
    private String description;
    private String title;
    private String taskDescription;
    private Task.Status defaultStatus;
    private Task.Priority defaultPriority;
    private Double estimatedHours;
    private Set<String> defaultTags;
    private UUID createdBy;
    private String createdByName;
    private UUID projectId;
    private String projectName;
    private TaskTemplate.TemplateCategory category;
    private Boolean isPublic;
    private Boolean isActive;
    private Integer usageCount;
    private Instant createdAt;
    private Instant updatedAt;
    private UUID parentTemplateId;
    private Set<CustomFieldResponse> customFields;
    private Set<TaskTemplateResponse> subTaskTemplates;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomFieldResponse {
        private String name;
        private String type;
        private String defaultValue;
        private Boolean required;
        private String options;
    }
}
