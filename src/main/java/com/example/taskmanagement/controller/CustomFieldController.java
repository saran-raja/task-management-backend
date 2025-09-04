package com.example.taskmanagement.controller;

import com.example.taskmanagement.dto.CustomFieldDefinitionRequest;
import com.example.taskmanagement.dto.CustomFieldDefinitionResponse;
import com.example.taskmanagement.dto.TaskCustomFieldValueRequest;
import com.example.taskmanagement.dto.TaskCustomFieldValueResponse;
import com.example.taskmanagement.entity.CustomFieldDefinition;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.security.UserPrincipal;
import com.example.taskmanagement.service.CustomFieldService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/custom-fields")
@RequiredArgsConstructor
public class CustomFieldController {

    private final CustomFieldService customFieldService;

    // Field Definition Management
    @PostMapping("/definitions")
    public ResponseEntity<CustomResponse<CustomFieldDefinitionResponse>> createFieldDefinition(
            @Valid @RequestBody CustomFieldDefinitionRequest request) {
        String userId = getCurrentUserId();
        CustomResponse<CustomFieldDefinitionResponse> response = customFieldService.createFieldDefinition(request, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PutMapping("/definitions/{id}")
    public ResponseEntity<CustomResponse<CustomFieldDefinitionResponse>> updateFieldDefinition(
            @PathVariable UUID id,
            @Valid @RequestBody CustomFieldDefinitionRequest request) {
        String userId = getCurrentUserId();
        CustomResponse<CustomFieldDefinitionResponse> response = customFieldService.updateFieldDefinition(id, request, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @DeleteMapping("/definitions/{id}")
    public ResponseEntity<CustomResponse<Void>> deleteFieldDefinition(@PathVariable UUID id) {
        String userId = getCurrentUserId();
        CustomResponse<Void> response = customFieldService.deleteFieldDefinition(id, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/definitions/{id}")
    public ResponseEntity<CustomResponse<CustomFieldDefinitionResponse>> getFieldDefinition(@PathVariable UUID id) {
        CustomResponse<CustomFieldDefinitionResponse> response = customFieldService.getFieldDefinition(id);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/definitions")
    public ResponseEntity<CustomResponse<Page<CustomFieldDefinitionResponse>>> getFieldDefinitions(Pageable pageable) {
        CustomResponse<Page<CustomFieldDefinitionResponse>> response = customFieldService.getFieldDefinitions(pageable);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/definitions/available")
    public ResponseEntity<CustomResponse<List<CustomFieldDefinitionResponse>>> getAvailableFieldsForTask(
            @RequestParam(required = false) UUID taskId,
            @RequestParam(required = false) UUID projectId) {
        String userId = getCurrentUserId();
        CustomResponse<List<CustomFieldDefinitionResponse>> response = customFieldService.getAvailableFieldsForTask(taskId, projectId, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/definitions/scope/{scope}")
    public ResponseEntity<CustomResponse<List<CustomFieldDefinitionResponse>>> getFieldsByScope(
            @PathVariable CustomFieldDefinition.FieldScope scope) {
        CustomResponse<List<CustomFieldDefinitionResponse>> response = customFieldService.getFieldsByScope(scope);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/definitions/project/{projectId}")
    public ResponseEntity<CustomResponse<List<CustomFieldDefinitionResponse>>> getFieldsByProject(
            @PathVariable UUID projectId) {
        CustomResponse<List<CustomFieldDefinitionResponse>> response = customFieldService.getFieldsByProject(projectId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/definitions/user")
    public ResponseEntity<CustomResponse<List<CustomFieldDefinitionResponse>>> getUserFields() {
        String userId = getCurrentUserId();
        CustomResponse<List<CustomFieldDefinitionResponse>> response = customFieldService.getUserFields(userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    // Task Custom Field Values Management
    @PostMapping("/values")
    public ResponseEntity<CustomResponse<List<TaskCustomFieldValueResponse>>> saveTaskCustomFieldValues(
            @Valid @RequestBody TaskCustomFieldValueRequest request) {
        String userId = getCurrentUserId();
        CustomResponse<List<TaskCustomFieldValueResponse>> response = customFieldService.saveTaskCustomFieldValues(request, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/values/task/{taskId}")
    public ResponseEntity<CustomResponse<List<TaskCustomFieldValueResponse>>> getTaskCustomFieldValues(
            @PathVariable UUID taskId) {
        CustomResponse<List<TaskCustomFieldValueResponse>> response = customFieldService.getTaskCustomFieldValues(taskId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PutMapping("/values/task/{taskId}/field/{fieldDefinitionId}")
    public ResponseEntity<CustomResponse<TaskCustomFieldValueResponse>> updateTaskCustomFieldValue(
            @PathVariable UUID taskId,
            @PathVariable UUID fieldDefinitionId,
            @RequestBody String value) {
        String userId = getCurrentUserId();
        CustomResponse<TaskCustomFieldValueResponse> response = customFieldService.updateTaskCustomFieldValue(taskId, fieldDefinitionId, value, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @DeleteMapping("/values/task/{taskId}/field/{fieldDefinitionId}")
    public ResponseEntity<CustomResponse<Void>> deleteTaskCustomFieldValue(
            @PathVariable UUID taskId,
            @PathVariable UUID fieldDefinitionId) {
        String userId = getCurrentUserId();
        CustomResponse<Void> response = customFieldService.deleteTaskCustomFieldValue(taskId, fieldDefinitionId, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    // Utility endpoints
    @PostMapping("/validate")
    public ResponseEntity<CustomResponse<Boolean>> validateFieldValue(
            @RequestParam UUID fieldDefinitionId,
            @RequestBody String value) {
        CustomResponse<Boolean> response = customFieldService.validateFieldValue(fieldDefinitionId, value);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping("/format")
    public ResponseEntity<CustomResponse<String>> formatFieldValueForDisplay(
            @RequestParam UUID fieldDefinitionId,
            @RequestBody String value) {
        CustomResponse<String> response = customFieldService.formatFieldValueForDisplay(fieldDefinitionId, value);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    private String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userPrincipal.getUserId();
    }
}
