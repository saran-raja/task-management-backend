package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.dto.TaskTemplateRequest;
import com.example.taskmanagement.dto.TaskTemplateResponse;
import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.entity.TaskTemplate;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.entity.Project;
import com.example.taskmanagement.repository.TaskTemplateRepository;
import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.repository.ProjectRepository;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.service.TaskTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.HashSet;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TaskTemplateServiceImpl implements TaskTemplateService {

    private final TaskTemplateRepository taskTemplateRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    @Override
    public CustomResponse<TaskTemplateResponse> createTemplate(TaskTemplateRequest request, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);

            TaskTemplate template = TaskTemplate.builder()
                .name(request.getName())
                .description(request.getDescription())
                .title(request.getTitle())
                .taskDescription(request.getTaskDescription())
                .defaultStatus(request.getDefaultStatus() != null ? request.getDefaultStatus() : Task.Status.TODO)
                .defaultPriority(request.getDefaultPriority() != null ? request.getDefaultPriority() : Task.Priority.MEDIUM)
                .estimatedHours(request.getEstimatedHours())
                .defaultTags(request.getDefaultTags())
                .createdBy(userUuid)
                .projectId(request.getProjectId())
                .category(request.getCategory() != null ? request.getCategory() : TaskTemplate.TemplateCategory.GENERAL)
                .isPublic(request.getIsPublic() != null ? request.getIsPublic() : false)
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .usageCount(0)
                .build();

            // Handle parent template
            if (request.getParentTemplateId() != null) {
                Optional<TaskTemplate> parentTemplate = taskTemplateRepository.findById(request.getParentTemplateId());
                if (parentTemplate.isPresent()) {
                    template.setParentTemplate(parentTemplate.get());
                }
            }

            // Handle custom fields
            if (request.getCustomFields() != null) {
                Set<TaskTemplate.CustomField> customFields = request.getCustomFields().stream()
                    .map(cf -> TaskTemplate.CustomField.builder()
                        .name(cf.getName())
                        .type(cf.getType())
                        .defaultValue(cf.getDefaultValue())
                        .required(cf.getRequired())
                        .options(cf.getOptions())
                        .build())
                    .collect(Collectors.toSet());
                template.setCustomFields(customFields);
            }

            TaskTemplate savedTemplate = taskTemplateRepository.save(template);

            // Handle subtask templates
            if (request.getSubTaskTemplates() != null && !request.getSubTaskTemplates().isEmpty()) {
                Set<TaskTemplate> subTaskTemplates = new HashSet<>();
                for (TaskTemplateRequest.SubTaskTemplateRequest subTaskRequest : request.getSubTaskTemplates()) {
                    TaskTemplate subTemplate = TaskTemplate.builder()
                        .name(subTaskRequest.getTitle())
                        .title(subTaskRequest.getTitle())
                        .taskDescription(subTaskRequest.getTaskDescription())
                        .defaultStatus(subTaskRequest.getDefaultStatus() != null ? subTaskRequest.getDefaultStatus() : Task.Status.TODO)
                        .defaultPriority(subTaskRequest.getDefaultPriority() != null ? subTaskRequest.getDefaultPriority() : Task.Priority.MEDIUM)
                        .estimatedHours(subTaskRequest.getEstimatedHours())
                        .defaultTags(subTaskRequest.getDefaultTags())
                        .createdBy(userUuid)
                        .parentTemplate(savedTemplate)
                        .category(template.getCategory())
                        .isPublic(false)
                        .isActive(true)
                        .usageCount(0)
                        .build();

                    if (subTaskRequest.getCustomFields() != null) {
                        Set<TaskTemplate.CustomField> subCustomFields = subTaskRequest.getCustomFields().stream()
                            .map(cf -> TaskTemplate.CustomField.builder()
                                .name(cf.getName())
                                .type(cf.getType())
                                .defaultValue(cf.getDefaultValue())
                                .required(cf.getRequired())
                                .options(cf.getOptions())
                                .build())
                            .collect(Collectors.toSet());
                        subTemplate.setCustomFields(subCustomFields);
                    }

                    subTaskTemplates.add(subTemplate);
                }
                taskTemplateRepository.saveAll(subTaskTemplates);
            }

            TaskTemplateResponse response = mapToResponse(savedTemplate);
            log.info("Template created successfully: {} by user: {}", savedTemplate.getName(), userId);
            return CustomResponse.success(response, "Template created successfully", HttpStatus.CREATED);

        } catch (Exception e) {
            log.error("Error creating template for user: {}", userId, e);
            return CustomResponse.error("Failed to create template: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<TaskTemplateResponse> updateTemplate(UUID id, TaskTemplateRequest request, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            
            Optional<TaskTemplate> optionalTemplate = taskTemplateRepository.findById(id);
            if (optionalTemplate.isEmpty()) {
                return CustomResponse.error("Template not found", HttpStatus.NOT_FOUND);
            }

            TaskTemplate template = optionalTemplate.get();
            if (!template.getCreatedBy().equals(userUuid)) {
                return CustomResponse.error("Unauthorized to update this template", HttpStatus.FORBIDDEN);
            }

            // Update fields
            template.setName(request.getName());
            template.setDescription(request.getDescription());
            template.setTitle(request.getTitle());
            template.setTaskDescription(request.getTaskDescription());
            if (request.getDefaultStatus() != null) template.setDefaultStatus(request.getDefaultStatus());
            if (request.getDefaultPriority() != null) template.setDefaultPriority(request.getDefaultPriority());
            template.setEstimatedHours(request.getEstimatedHours());
            template.setDefaultTags(request.getDefaultTags());
            template.setProjectId(request.getProjectId());
            if (request.getCategory() != null) template.setCategory(request.getCategory());
            if (request.getIsPublic() != null) template.setIsPublic(request.getIsPublic());
            if (request.getIsActive() != null) template.setIsActive(request.getIsActive());

            // Update custom fields
            if (request.getCustomFields() != null) {
                Set<TaskTemplate.CustomField> customFields = request.getCustomFields().stream()
                    .map(cf -> TaskTemplate.CustomField.builder()
                        .name(cf.getName())
                        .type(cf.getType())
                        .defaultValue(cf.getDefaultValue())
                        .required(cf.getRequired())
                        .options(cf.getOptions())
                        .build())
                    .collect(Collectors.toSet());
                template.setCustomFields(customFields);
            }

            TaskTemplate savedTemplate = taskTemplateRepository.save(template);
            TaskTemplateResponse response = mapToResponse(savedTemplate);

            return CustomResponse.success(response, "Template updated successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error updating template: {}", id, e);
            return CustomResponse.error("Failed to update template: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<Void> deleteTemplate(UUID id, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            
            Optional<TaskTemplate> optionalTemplate = taskTemplateRepository.findById(id);
            if (optionalTemplate.isEmpty()) {
                return CustomResponse.error("Template not found", HttpStatus.NOT_FOUND);
            }

            TaskTemplate template = optionalTemplate.get();
            if (!template.getCreatedBy().equals(userUuid)) {
                return CustomResponse.error("Unauthorized to delete this template", HttpStatus.FORBIDDEN);
            }

            taskTemplateRepository.delete(template);
            return CustomResponse.success(null, "Template deleted successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error deleting template: {}", id, e);
            return CustomResponse.error("Failed to delete template: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<TaskTemplateResponse> getTemplate(UUID id, String userId) {
        try {
            Optional<TaskTemplate> optionalTemplate = taskTemplateRepository.findById(id);
            if (optionalTemplate.isEmpty()) {
                return CustomResponse.error("Template not found", HttpStatus.NOT_FOUND);
            }

            TaskTemplate template = optionalTemplate.get();
            TaskTemplateResponse response = mapToResponse(template);
            return CustomResponse.success(response, "Template retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving template: {}", id, e);
            return CustomResponse.error("Failed to retrieve template: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<Page<TaskTemplateResponse>> getTemplatesByUser(String userId, Pageable pageable) {
        try {
            UUID userUuid = UUID.fromString(userId);
            Page<TaskTemplate> templates = taskTemplateRepository.findByCreatedBy(userUuid, pageable);
            Page<TaskTemplateResponse> responses = templates.map(this::mapToResponse);
            
            return CustomResponse.success(responses, "Templates retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving templates for user: {}", userId, e);
            return CustomResponse.error("Failed to retrieve templates: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<List<TaskTemplateResponse>> getPublicTemplates() {
        try {
            List<TaskTemplate> templates = taskTemplateRepository.findByIsPublicTrueAndIsActiveTrueOrderByUsageCountDesc();
            List<TaskTemplateResponse> responses = templates.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
            
            return CustomResponse.success(responses, "Public templates retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving public templates", e);
            return CustomResponse.error("Failed to retrieve public templates: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<Page<TaskTemplateResponse>> getTemplatesByCategory(TaskTemplate.TemplateCategory category, Pageable pageable) {
        try {
            Page<TaskTemplate> templates = taskTemplateRepository.findByCategory(category, pageable);
            Page<TaskTemplateResponse> responses = templates.map(this::mapToResponse);
            
            return CustomResponse.success(responses, "Templates retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving templates by category: {}", category, e);
            return CustomResponse.error("Failed to retrieve templates: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<List<TaskTemplateResponse>> getAvailableTemplatesForUser(String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            List<TaskTemplate> templates = taskTemplateRepository.findAvailableTemplatesForUser(userUuid);
            List<TaskTemplateResponse> responses = templates.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
            
            return CustomResponse.success(responses, "Available templates retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving available templates for user: {}", userId, e);
            return CustomResponse.error("Failed to retrieve available templates: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<Page<TaskTemplateResponse>> searchTemplates(String userId, String searchTerm, Pageable pageable) {
        try {
            UUID userUuid = UUID.fromString(userId);
            Page<TaskTemplate> templates = taskTemplateRepository.searchTemplatesForUser(userUuid, searchTerm, pageable);
            Page<TaskTemplateResponse> responses = templates.map(this::mapToResponse);
            
            return CustomResponse.success(responses, "Templates found successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error searching templates for user: {}", userId, e);
            return CustomResponse.error("Failed to search templates: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<List<TaskTemplateResponse>> getTemplatesByProject(UUID projectId) {
        try {
            List<TaskTemplate> templates = taskTemplateRepository.findByProjectIdAndIsActiveTrueOrderByCreatedAtDesc(projectId);
            List<TaskTemplateResponse> responses = templates.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
            
            return CustomResponse.success(responses, "Project templates retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving templates for project: {}", projectId, e);
            return CustomResponse.error("Failed to retrieve project templates: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<List<TaskTemplateResponse>> getMostUsedTemplates(int limit) {
        try {
            Pageable pageable = PageRequest.of(0, limit);
            List<TaskTemplate> templates = taskTemplateRepository.findMostUsedTemplates(pageable);
            List<TaskTemplateResponse> responses = templates.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
            
            return CustomResponse.success(responses, "Most used templates retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving most used templates", e);
            return CustomResponse.error("Failed to retrieve most used templates: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<TaskTemplateResponse> duplicateTemplate(UUID id, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            
            Optional<TaskTemplate> optionalTemplate = taskTemplateRepository.findById(id);
            if (optionalTemplate.isEmpty()) {
                return CustomResponse.error("Template not found", HttpStatus.NOT_FOUND);
            }

            TaskTemplate originalTemplate = optionalTemplate.get();
            
            TaskTemplate duplicatedTemplate = TaskTemplate.builder()
                .name(originalTemplate.getName() + " (Copy)")
                .description(originalTemplate.getDescription())
                .title(originalTemplate.getTitle())
                .taskDescription(originalTemplate.getTaskDescription())
                .defaultStatus(originalTemplate.getDefaultStatus())
                .defaultPriority(originalTemplate.getDefaultPriority())
                .estimatedHours(originalTemplate.getEstimatedHours())
                .defaultTags(originalTemplate.getDefaultTags())
                .createdBy(userUuid)
                .projectId(originalTemplate.getProjectId())
                .category(originalTemplate.getCategory())
                .isPublic(false) // Duplicated templates are private by default
                .isActive(true)
                .customFields(originalTemplate.getCustomFields())
                .usageCount(0)
                .build();

            TaskTemplate savedTemplate = taskTemplateRepository.save(duplicatedTemplate);
            TaskTemplateResponse response = mapToResponse(savedTemplate);

            return CustomResponse.success(response, "Template duplicated successfully", HttpStatus.CREATED);

        } catch (Exception e) {
            log.error("Error duplicating template: {}", id, e);
            return CustomResponse.error("Failed to duplicate template: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<Void> incrementUsageCount(UUID templateId) {
        try {
            Optional<TaskTemplate> optionalTemplate = taskTemplateRepository.findById(templateId);
            if (optionalTemplate.isPresent()) {
                TaskTemplate template = optionalTemplate.get();
                template.setUsageCount(template.getUsageCount() + 1);
                taskTemplateRepository.save(template);
            }
            
            return CustomResponse.success(null, "Usage count incremented", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error incrementing usage count for template: {}", templateId, e);
            return CustomResponse.error("Failed to increment usage count: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<List<TaskTemplateResponse>> getRootTemplatesForUser(String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            List<TaskTemplate> templates = taskTemplateRepository.findRootTemplatesForUser(userUuid);
            List<TaskTemplateResponse> responses = templates.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
            
            return CustomResponse.success(responses, "Root templates retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving root templates for user: {}", userId, e);
            return CustomResponse.error("Failed to retrieve root templates: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<List<TaskTemplateResponse>> getSubTaskTemplates(UUID parentTemplateId) {
        try {
            List<TaskTemplate> templates = taskTemplateRepository.findByParentTemplateIdOrderByCreatedAtAsc(parentTemplateId);
            List<TaskTemplateResponse> responses = templates.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
            
            return CustomResponse.success(responses, "Subtask templates retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving subtask templates for parent: {}", parentTemplateId, e);
            return CustomResponse.error("Failed to retrieve subtask templates: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private TaskTemplateResponse mapToResponse(TaskTemplate template) {
        String createdByName = getUserName(template.getCreatedBy());
        String projectName = getProjectName(template.getProjectId());

        Set<TaskTemplateResponse.CustomFieldResponse> customFieldResponses = null;
        if (template.getCustomFields() != null) {
            customFieldResponses = template.getCustomFields().stream()
                .map(cf -> TaskTemplateResponse.CustomFieldResponse.builder()
                    .name(cf.getName())
                    .type(cf.getType())
                    .defaultValue(cf.getDefaultValue())
                    .required(cf.getRequired())
                    .options(cf.getOptions())
                    .build())
                .collect(Collectors.toSet());
        }

        Set<TaskTemplateResponse> subTaskTemplateResponses = null;
        if (template.getSubTaskTemplates() != null) {
            subTaskTemplateResponses = template.getSubTaskTemplates().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toSet());
        }

        return TaskTemplateResponse.builder()
            .id(template.getId())
            .name(template.getName())
            .description(template.getDescription())
            .title(template.getTitle())
            .taskDescription(template.getTaskDescription())
            .defaultStatus(template.getDefaultStatus())
            .defaultPriority(template.getDefaultPriority())
            .estimatedHours(template.getEstimatedHours())
            .defaultTags(template.getDefaultTags())
            .createdBy(template.getCreatedBy())
            .createdByName(createdByName)
            .projectId(template.getProjectId())
            .projectName(projectName)
            .category(template.getCategory())
            .isPublic(template.getIsPublic())
            .isActive(template.getIsActive())
            .usageCount(template.getUsageCount())
            .createdAt(template.getCreatedAt())
            .updatedAt(template.getUpdatedAt())
            .parentTemplateId(template.getParentTemplate() != null ? template.getParentTemplate().getId() : null)
            .customFields(customFieldResponses)
            .subTaskTemplates(subTaskTemplateResponses)
            .build();
    }

    private String getUserName(UUID userId) {
        try {
            Optional<User> user = userRepository.findById(userId);
            if (user.isPresent()) {
                User u = user.get();
                return (u.getFirstName() != null ? u.getFirstName() : "") + 
                       (u.getLastName() != null ? " " + u.getLastName() : "");
            }
        } catch (Exception e) {
            log.warn("Could not fetch user name for ID: {}", userId);
        }
        return "Unknown User";
    }

    private String getProjectName(UUID projectId) {
        if (projectId == null) return null;
        
        try {
            Optional<Project> project = projectRepository.findById(projectId);
            return project.map(Project::getName).orElse("Unknown Project");
        } catch (Exception e) {
            log.warn("Could not fetch project name for ID: {}", projectId);
            return "Unknown Project";
        }
    }
}
