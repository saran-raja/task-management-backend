package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.dto.CustomFieldDefinitionRequest;
import com.example.taskmanagement.dto.CustomFieldDefinitionResponse;
import com.example.taskmanagement.dto.TaskCustomFieldValueRequest;
import com.example.taskmanagement.dto.TaskCustomFieldValueResponse;
import com.example.taskmanagement.entity.CustomFieldDefinition;
import com.example.taskmanagement.entity.TaskCustomFieldValue;
import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.entity.Project;
import com.example.taskmanagement.repository.CustomFieldDefinitionRepository;
import com.example.taskmanagement.repository.TaskCustomFieldValueRepository;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.repository.ProjectRepository;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.service.CustomFieldService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CustomFieldServiceImpl implements CustomFieldService {

    private final CustomFieldDefinitionRepository fieldDefinitionRepository;
    private final TaskCustomFieldValueRepository fieldValueRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    @Override
    public CustomResponse<CustomFieldDefinitionResponse> createFieldDefinition(CustomFieldDefinitionRequest request, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);

            // Check if field key already exists
            if (fieldDefinitionRepository.existsByFieldKeyAndActiveTrue(request.getFieldKey())) {
                return CustomResponse.error("Field key already exists", HttpStatus.BAD_REQUEST);
            }

            CustomFieldDefinition fieldDefinition = CustomFieldDefinition.builder()
                .name(request.getName())
                .fieldKey(request.getFieldKey())
                .description(request.getDescription())
                .fieldType(request.getFieldType())
                .options(request.getOptions())
                .defaultValue(request.getDefaultValue())
                .required(request.getRequired() != null ? request.getRequired() : false)
                .active(request.getActive() != null ? request.getActive() : true)
                .scope(request.getScope() != null ? request.getScope() : CustomFieldDefinition.FieldScope.GLOBAL)
                .projectId(request.getProjectId())
                .createdBy(userUuid)
                .displayOrder(request.getDisplayOrder())
                .build();

            CustomFieldDefinition savedDefinition = fieldDefinitionRepository.save(fieldDefinition);
            CustomFieldDefinitionResponse response = mapToDefinitionResponse(savedDefinition);

            log.info("Custom field definition created: {} by user: {}", savedDefinition.getName(), userId);
            return CustomResponse.success(response, "Field definition created successfully", HttpStatus.CREATED);

        } catch (Exception e) {
            log.error("Error creating field definition for user: {}", userId, e);
            return CustomResponse.error("Failed to create field definition: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<CustomFieldDefinitionResponse> updateFieldDefinition(UUID id, CustomFieldDefinitionRequest request, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            
            Optional<CustomFieldDefinition> optionalDefinition = fieldDefinitionRepository.findById(id);
            if (optionalDefinition.isEmpty()) {
                return CustomResponse.error("Field definition not found", HttpStatus.NOT_FOUND);
            }

            CustomFieldDefinition definition = optionalDefinition.get();
            
            // Check permissions - only creator can modify user-scoped fields
            if (definition.getScope() == CustomFieldDefinition.FieldScope.USER && 
                !definition.getCreatedBy().equals(userUuid)) {
                return CustomResponse.error("Unauthorized to update this field definition", HttpStatus.FORBIDDEN);
            }

            // Update fields
            definition.setName(request.getName());
            definition.setDescription(request.getDescription());
            definition.setFieldType(request.getFieldType());
            definition.setOptions(request.getOptions());
            definition.setDefaultValue(request.getDefaultValue());
            if (request.getRequired() != null) definition.setRequired(request.getRequired());
            if (request.getActive() != null) definition.setActive(request.getActive());
            if (request.getDisplayOrder() != null) definition.setDisplayOrder(request.getDisplayOrder());

            CustomFieldDefinition savedDefinition = fieldDefinitionRepository.save(definition);
            CustomFieldDefinitionResponse response = mapToDefinitionResponse(savedDefinition);

            return CustomResponse.success(response, "Field definition updated successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error updating field definition: {}", id, e);
            return CustomResponse.error("Failed to update field definition: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<Void> deleteFieldDefinition(UUID id, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            
            Optional<CustomFieldDefinition> optionalDefinition = fieldDefinitionRepository.findById(id);
            if (optionalDefinition.isEmpty()) {
                return CustomResponse.error("Field definition not found", HttpStatus.NOT_FOUND);
            }

            CustomFieldDefinition definition = optionalDefinition.get();
            
            // Check permissions
            if (definition.getScope() == CustomFieldDefinition.FieldScope.USER && 
                !definition.getCreatedBy().equals(userUuid)) {
                return CustomResponse.error("Unauthorized to delete this field definition", HttpStatus.FORBIDDEN);
            }

            // Check if field is being used
            Long usageCount = fieldValueRepository.countUsageByFieldDefinition(id);
            if (usageCount > 0) {
                // Soft delete - mark as inactive instead of hard delete
                definition.setActive(false);
                fieldDefinitionRepository.save(definition);
                return CustomResponse.success(null, "Field definition deactivated (was in use)", HttpStatus.OK);
            } else {
                fieldDefinitionRepository.delete(definition);
                return CustomResponse.success(null, "Field definition deleted successfully", HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("Error deleting field definition: {}", id, e);
            return CustomResponse.error("Failed to delete field definition: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<CustomFieldDefinitionResponse> getFieldDefinition(UUID id) {
        try {
            Optional<CustomFieldDefinition> optionalDefinition = fieldDefinitionRepository.findById(id);
            if (optionalDefinition.isEmpty()) {
                return CustomResponse.error("Field definition not found", HttpStatus.NOT_FOUND);
            }

            CustomFieldDefinitionResponse response = mapToDefinitionResponse(optionalDefinition.get());
            return CustomResponse.success(response, "Field definition retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving field definition: {}", id, e);
            return CustomResponse.error("Failed to retrieve field definition: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<Page<CustomFieldDefinitionResponse>> getFieldDefinitions(Pageable pageable) {
        try {
            Page<CustomFieldDefinition> definitions = fieldDefinitionRepository.findByActiveTrue(pageable);
            Page<CustomFieldDefinitionResponse> responses = definitions.map(this::mapToDefinitionResponse);
            
            return CustomResponse.success(responses, "Field definitions retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving field definitions", e);
            return CustomResponse.error("Failed to retrieve field definitions: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<List<CustomFieldDefinitionResponse>> getAvailableFieldsForTask(UUID taskId, UUID projectId, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            List<CustomFieldDefinition> definitions = fieldDefinitionRepository.findAvailableFieldsForTask(projectId, userUuid);
            List<CustomFieldDefinitionResponse> responses = definitions.stream()
                .map(this::mapToDefinitionResponse)
                .collect(Collectors.toList());
            
            return CustomResponse.success(responses, "Available fields retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving available fields for task: {}", taskId, e);
            return CustomResponse.error("Failed to retrieve available fields: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<List<CustomFieldDefinitionResponse>> getFieldsByScope(CustomFieldDefinition.FieldScope scope) {
        try {
            List<CustomFieldDefinition> definitions = fieldDefinitionRepository.findByScopeAndActiveTrueOrderByDisplayOrderAsc(scope);
            List<CustomFieldDefinitionResponse> responses = definitions.stream()
                .map(this::mapToDefinitionResponse)
                .collect(Collectors.toList());
            
            return CustomResponse.success(responses, "Fields retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving fields by scope: {}", scope, e);
            return CustomResponse.error("Failed to retrieve fields: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<List<CustomFieldDefinitionResponse>> getFieldsByProject(UUID projectId) {
        try {
            List<CustomFieldDefinition> definitions = fieldDefinitionRepository.findByProjectIdAndActiveTrueOrderByDisplayOrderAsc(projectId);
            List<CustomFieldDefinitionResponse> responses = definitions.stream()
                .map(this::mapToDefinitionResponse)
                .collect(Collectors.toList());
            
            return CustomResponse.success(responses, "Project fields retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving fields for project: {}", projectId, e);
            return CustomResponse.error("Failed to retrieve project fields: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<List<CustomFieldDefinitionResponse>> getUserFields(String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            List<CustomFieldDefinition> definitions = fieldDefinitionRepository.findByCreatedByAndActiveTrueOrderByDisplayOrderAsc(userUuid);
            List<CustomFieldDefinitionResponse> responses = definitions.stream()
                .map(this::mapToDefinitionResponse)
                .collect(Collectors.toList());
            
            return CustomResponse.success(responses, "User fields retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving fields for user: {}", userId, e);
            return CustomResponse.error("Failed to retrieve user fields: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<List<TaskCustomFieldValueResponse>> saveTaskCustomFieldValues(TaskCustomFieldValueRequest request, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            UUID taskId = request.getTaskId();

            // Verify task exists and user has permission
            Optional<Task> optionalTask = taskRepository.findById(taskId);
            if (optionalTask.isEmpty()) {
                return CustomResponse.error("Task not found", HttpStatus.NOT_FOUND);
            }

            Task task = optionalTask.get();
            if (!canUserModifyTask(task, userUuid)) {
                return CustomResponse.error("Unauthorized to modify this task", HttpStatus.FORBIDDEN);
            }

            List<TaskCustomFieldValue> savedValues = request.getCustomFieldValues().stream()
                .map(cfv -> {
                    Optional<TaskCustomFieldValue> existingValue = fieldValueRepository
                        .findByTaskIdAndFieldDefinitionId(taskId, cfv.getFieldDefinitionId());

                    TaskCustomFieldValue value;
                    if (existingValue.isPresent()) {
                        value = existingValue.get();
                        value.setValue(cfv.getValue());
                    } else {
                        Optional<CustomFieldDefinition> fieldDef = fieldDefinitionRepository.findById(cfv.getFieldDefinitionId());
                        if (fieldDef.isEmpty()) {
                            throw new RuntimeException("Field definition not found: " + cfv.getFieldDefinitionId());
                        }

                        value = TaskCustomFieldValue.builder()
                            .taskId(taskId)
                            .fieldDefinition(fieldDef.get())
                            .value(cfv.getValue())
                            .build();
                    }

                    return fieldValueRepository.save(value);
                })
                .collect(Collectors.toList());

            List<TaskCustomFieldValueResponse> responses = savedValues.stream()
                .map(this::mapToValueResponse)
                .collect(Collectors.toList());

            return CustomResponse.success(responses, "Custom field values saved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error saving custom field values for task: {}", request.getTaskId(), e);
            return CustomResponse.error("Failed to save custom field values: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<List<TaskCustomFieldValueResponse>> getTaskCustomFieldValues(UUID taskId) {
        try {
            List<TaskCustomFieldValue> values = fieldValueRepository.findActiveFieldValuesByTaskId(taskId);
            List<TaskCustomFieldValueResponse> responses = values.stream()
                .map(this::mapToValueResponse)
                .collect(Collectors.toList());
            
            return CustomResponse.success(responses, "Custom field values retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving custom field values for task: {}", taskId, e);
            return CustomResponse.error("Failed to retrieve custom field values: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<TaskCustomFieldValueResponse> updateTaskCustomFieldValue(UUID taskId, UUID fieldDefinitionId, String value, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);

            // Verify task exists and user has permission
            Optional<Task> optionalTask = taskRepository.findById(taskId);
            if (optionalTask.isEmpty()) {
                return CustomResponse.error("Task not found", HttpStatus.NOT_FOUND);
            }

            Task task = optionalTask.get();
            if (!canUserModifyTask(task, userUuid)) {
                return CustomResponse.error("Unauthorized to modify this task", HttpStatus.FORBIDDEN);
            }

            Optional<TaskCustomFieldValue> existingValue = fieldValueRepository
                .findByTaskIdAndFieldDefinitionId(taskId, fieldDefinitionId);

            TaskCustomFieldValue fieldValue;
            if (existingValue.isPresent()) {
                fieldValue = existingValue.get();
                fieldValue.setValue(value);
            } else {
                Optional<CustomFieldDefinition> fieldDef = fieldDefinitionRepository.findById(fieldDefinitionId);
                if (fieldDef.isEmpty()) {
                    return CustomResponse.error("Field definition not found", HttpStatus.NOT_FOUND);
                }

                fieldValue = TaskCustomFieldValue.builder()
                    .taskId(taskId)
                    .fieldDefinition(fieldDef.get())
                    .value(value)
                    .build();
            }

            TaskCustomFieldValue savedValue = fieldValueRepository.save(fieldValue);
            TaskCustomFieldValueResponse response = mapToValueResponse(savedValue);

            return CustomResponse.success(response, "Custom field value updated successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error updating custom field value for task: {}", taskId, e);
            return CustomResponse.error("Failed to update custom field value: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<Void> deleteTaskCustomFieldValue(UUID taskId, UUID fieldDefinitionId, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);

            // Verify task exists and user has permission
            Optional<Task> optionalTask = taskRepository.findById(taskId);
            if (optionalTask.isEmpty()) {
                return CustomResponse.error("Task not found", HttpStatus.NOT_FOUND);
            }

            Task task = optionalTask.get();
            if (!canUserModifyTask(task, userUuid)) {
                return CustomResponse.error("Unauthorized to modify this task", HttpStatus.FORBIDDEN);
            }

            Optional<TaskCustomFieldValue> existingValue = fieldValueRepository
                .findByTaskIdAndFieldDefinitionId(taskId, fieldDefinitionId);

            if (existingValue.isPresent()) {
                fieldValueRepository.delete(existingValue.get());
                return CustomResponse.success(null, "Custom field value deleted successfully", HttpStatus.OK);
            } else {
                return CustomResponse.error("Custom field value not found", HttpStatus.NOT_FOUND);
            }

        } catch (Exception e) {
            log.error("Error deleting custom field value for task: {}", taskId, e);
            return CustomResponse.error("Failed to delete custom field value: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<Boolean> validateFieldValue(UUID fieldDefinitionId, String value) {
        try {
            Optional<CustomFieldDefinition> optionalDefinition = fieldDefinitionRepository.findById(fieldDefinitionId);
            if (optionalDefinition.isEmpty()) {
                return CustomResponse.error("Field definition not found", HttpStatus.NOT_FOUND);
            }

            CustomFieldDefinition definition = optionalDefinition.get();
            boolean isValid = validateValueByType(definition.getFieldType(), value, definition.getOptions());

            return CustomResponse.success(isValid, "Field value validation completed", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error validating field value", e);
            return CustomResponse.error("Failed to validate field value: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<String> formatFieldValueForDisplay(UUID fieldDefinitionId, String value) {
        try {
            Optional<CustomFieldDefinition> optionalDefinition = fieldDefinitionRepository.findById(fieldDefinitionId);
            if (optionalDefinition.isEmpty()) {
                return CustomResponse.error("Field definition not found", HttpStatus.NOT_FOUND);
            }

            CustomFieldDefinition definition = optionalDefinition.get();
            String displayValue = formatValueForDisplay(definition.getFieldType(), value);

            return CustomResponse.success(displayValue, "Field value formatted successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error formatting field value", e);
            return CustomResponse.error("Failed to format field value: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private boolean canUserModifyTask(Task task, UUID userUuid) {
        return userUuid.equals(task.getCreatedBy()) || 
               userUuid.equals(task.getAssignedTo()) ||
               (task.getAssignees() != null && task.getAssignees().contains(userUuid));
    }

    private boolean validateValueByType(CustomFieldDefinition.FieldType fieldType, String value, String options) {
        if (value == null || value.trim().isEmpty()) {
            return true; // Empty values are handled by required validation
        }

        switch (fieldType) {
            case NUMBER:
                try {
                    Integer.parseInt(value);
                    return true;
                } catch (NumberFormatException e) {
                    return false;
                }
            case DECIMAL:
                try {
                    Double.parseDouble(value);
                    return true;
                } catch (NumberFormatException e) {
                    return false;
                }
            case EMAIL:
                return value.matches("^[A-Za-z0-9+_.-]+@(.+)$");
            case URL:
                return value.matches("^(http|https)://.*$");
            case BOOLEAN:
                return "true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value);
            default:
                return true; // Other types are generally valid
        }
    }

    private String formatValueForDisplay(CustomFieldDefinition.FieldType fieldType, String value) {
        if (value == null || value.trim().isEmpty()) {
            return "";
        }

        switch (fieldType) {
            case BOOLEAN:
                return "true".equalsIgnoreCase(value) ? "Yes" : "No";
            case CURRENCY:
                try {
                    double amount = Double.parseDouble(value);
                    return String.format("$%.2f", amount);
                } catch (NumberFormatException e) {
                    return value;
                }
            default:
                return value;
        }
    }

    private CustomFieldDefinitionResponse mapToDefinitionResponse(CustomFieldDefinition definition) {
        String createdByName = getUserName(definition.getCreatedBy());
        String projectName = getProjectName(definition.getProjectId());
        Long usageCount = fieldValueRepository.countUsageByFieldDefinition(definition.getId());

        return CustomFieldDefinitionResponse.builder()
            .id(definition.getId())
            .name(definition.getName())
            .fieldKey(definition.getFieldKey())
            .description(definition.getDescription())
            .fieldType(definition.getFieldType())
            .options(definition.getOptions())
            .defaultValue(definition.getDefaultValue())
            .required(definition.getRequired())
            .active(definition.getActive())
            .scope(definition.getScope())
            .projectId(definition.getProjectId())
            .projectName(projectName)
            .createdBy(definition.getCreatedBy())
            .createdByName(createdByName)
            .displayOrder(definition.getDisplayOrder())
            .createdAt(definition.getCreatedAt())
            .updatedAt(definition.getUpdatedAt())
            .usageCount(usageCount)
            .build();
    }

    private TaskCustomFieldValueResponse mapToValueResponse(TaskCustomFieldValue value) {
        CustomFieldDefinition definition = value.getFieldDefinition();
        String displayValue = formatValueForDisplay(definition.getFieldType(), value.getValue());

        return TaskCustomFieldValueResponse.builder()
            .id(value.getId())
            .taskId(value.getTaskId())
            .fieldDefinitionId(definition.getId())
            .fieldName(definition.getName())
            .fieldKey(definition.getFieldKey())
            .fieldType(definition.getFieldType())
            .value(value.getValue())
            .displayValue(displayValue)
            .createdAt(value.getCreatedAt())
            .updatedAt(value.getUpdatedAt())
            .build();
    }

    private String getUserName(UUID userId) {
        if (userId == null) return null;
        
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
