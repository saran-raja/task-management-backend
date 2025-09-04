package com.example.taskmanagement.service;

import com.example.taskmanagement.dto.CustomFieldDefinitionRequest;
import com.example.taskmanagement.dto.CustomFieldDefinitionResponse;
import com.example.taskmanagement.dto.TaskCustomFieldValueRequest;
import com.example.taskmanagement.dto.TaskCustomFieldValueResponse;
import com.example.taskmanagement.entity.CustomFieldDefinition;
import com.example.taskmanagement.response.CustomResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface CustomFieldService {
    
    // Field Definition Management
    CustomResponse<CustomFieldDefinitionResponse> createFieldDefinition(CustomFieldDefinitionRequest request, String userId);
    
    CustomResponse<CustomFieldDefinitionResponse> updateFieldDefinition(UUID id, CustomFieldDefinitionRequest request, String userId);
    
    CustomResponse<Void> deleteFieldDefinition(UUID id, String userId);
    
    CustomResponse<CustomFieldDefinitionResponse> getFieldDefinition(UUID id);
    
    CustomResponse<Page<CustomFieldDefinitionResponse>> getFieldDefinitions(Pageable pageable);
    
    CustomResponse<List<CustomFieldDefinitionResponse>> getAvailableFieldsForTask(UUID taskId, UUID projectId, String userId);
    
    CustomResponse<List<CustomFieldDefinitionResponse>> getFieldsByScope(CustomFieldDefinition.FieldScope scope);
    
    CustomResponse<List<CustomFieldDefinitionResponse>> getFieldsByProject(UUID projectId);
    
    CustomResponse<List<CustomFieldDefinitionResponse>> getUserFields(String userId);
    
    // Task Custom Field Values Management
    CustomResponse<List<TaskCustomFieldValueResponse>> saveTaskCustomFieldValues(TaskCustomFieldValueRequest request, String userId);
    
    CustomResponse<List<TaskCustomFieldValueResponse>> getTaskCustomFieldValues(UUID taskId);
    
    CustomResponse<TaskCustomFieldValueResponse> updateTaskCustomFieldValue(UUID taskId, UUID fieldDefinitionId, String value, String userId);
    
    CustomResponse<Void> deleteTaskCustomFieldValue(UUID taskId, UUID fieldDefinitionId, String userId);
    
    // Utility methods
    CustomResponse<Boolean> validateFieldValue(UUID fieldDefinitionId, String value);
    
    CustomResponse<String> formatFieldValueForDisplay(UUID fieldDefinitionId, String value);
}
