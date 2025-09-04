package com.example.taskmanagement.controller;

import com.example.taskmanagement.dto.TaskTemplateRequest;
import com.example.taskmanagement.dto.TaskTemplateResponse;
import com.example.taskmanagement.entity.TaskTemplate;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.security.UserPrincipal;
import com.example.taskmanagement.service.TaskTemplateService;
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
@RequestMapping("/api/task-templates")
@RequiredArgsConstructor
public class TaskTemplateController {

    private final TaskTemplateService taskTemplateService;

    @PostMapping
    public ResponseEntity<CustomResponse<TaskTemplateResponse>> createTemplate(@Valid @RequestBody TaskTemplateRequest request) {
        String userId = getCurrentUserId();
        CustomResponse<TaskTemplateResponse> response = taskTemplateService.createTemplate(request, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomResponse<TaskTemplateResponse>> updateTemplate(
            @PathVariable UUID id, 
            @Valid @RequestBody TaskTemplateRequest request) {
        String userId = getCurrentUserId();
        CustomResponse<TaskTemplateResponse> response = taskTemplateService.updateTemplate(id, request, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CustomResponse<Void>> deleteTemplate(@PathVariable UUID id) {
        String userId = getCurrentUserId();
        CustomResponse<Void> response = taskTemplateService.deleteTemplate(id, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomResponse<TaskTemplateResponse>> getTemplate(@PathVariable UUID id) {
        String userId = getCurrentUserId();
        CustomResponse<TaskTemplateResponse> response = taskTemplateService.getTemplate(id, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/my-templates")
    public ResponseEntity<CustomResponse<Page<TaskTemplateResponse>>> getMyTemplates(Pageable pageable) {
        String userId = getCurrentUserId();
        CustomResponse<Page<TaskTemplateResponse>> response = taskTemplateService.getTemplatesByUser(userId, pageable);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/public")
    public ResponseEntity<CustomResponse<List<TaskTemplateResponse>>> getPublicTemplates() {
        CustomResponse<List<TaskTemplateResponse>> response = taskTemplateService.getPublicTemplates();
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<CustomResponse<Page<TaskTemplateResponse>>> getTemplatesByCategory(
            @PathVariable TaskTemplate.TemplateCategory category, 
            Pageable pageable) {
        CustomResponse<Page<TaskTemplateResponse>> response = taskTemplateService.getTemplatesByCategory(category, pageable);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/available")
    public ResponseEntity<CustomResponse<List<TaskTemplateResponse>>> getAvailableTemplates() {
        String userId = getCurrentUserId();
        CustomResponse<List<TaskTemplateResponse>> response = taskTemplateService.getAvailableTemplatesForUser(userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/search")
    public ResponseEntity<CustomResponse<Page<TaskTemplateResponse>>> searchTemplates(
            @RequestParam String searchTerm, 
            Pageable pageable) {
        String userId = getCurrentUserId();
        CustomResponse<Page<TaskTemplateResponse>> response = taskTemplateService.searchTemplates(userId, searchTerm, pageable);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<CustomResponse<List<TaskTemplateResponse>>> getTemplatesByProject(@PathVariable UUID projectId) {
        CustomResponse<List<TaskTemplateResponse>> response = taskTemplateService.getTemplatesByProject(projectId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/most-used")
    public ResponseEntity<CustomResponse<List<TaskTemplateResponse>>> getMostUsedTemplates(
            @RequestParam(defaultValue = "10") int limit) {
        CustomResponse<List<TaskTemplateResponse>> response = taskTemplateService.getMostUsedTemplates(limit);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping("/{id}/duplicate")
    public ResponseEntity<CustomResponse<TaskTemplateResponse>> duplicateTemplate(@PathVariable UUID id) {
        String userId = getCurrentUserId();
        CustomResponse<TaskTemplateResponse> response = taskTemplateService.duplicateTemplate(id, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping("/{id}/use")
    public ResponseEntity<CustomResponse<Void>> incrementUsageCount(@PathVariable UUID id) {
        CustomResponse<Void> response = taskTemplateService.incrementUsageCount(id);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/root")
    public ResponseEntity<CustomResponse<List<TaskTemplateResponse>>> getRootTemplates() {
        String userId = getCurrentUserId();
        CustomResponse<List<TaskTemplateResponse>> response = taskTemplateService.getRootTemplatesForUser(userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/{parentId}/subtasks")
    public ResponseEntity<CustomResponse<List<TaskTemplateResponse>>> getSubTaskTemplates(@PathVariable UUID parentId) {
        CustomResponse<List<TaskTemplateResponse>> response = taskTemplateService.getSubTaskTemplates(parentId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    private String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userPrincipal.getUserId();
    }
}
