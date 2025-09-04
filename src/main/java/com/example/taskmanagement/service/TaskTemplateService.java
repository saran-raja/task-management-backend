package com.example.taskmanagement.service;

import com.example.taskmanagement.dto.TaskTemplateRequest;
import com.example.taskmanagement.dto.TaskTemplateResponse;
import com.example.taskmanagement.entity.TaskTemplate;
import com.example.taskmanagement.response.CustomResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface TaskTemplateService {
    
    CustomResponse<TaskTemplateResponse> createTemplate(TaskTemplateRequest request, String userId);
    
    CustomResponse<TaskTemplateResponse> updateTemplate(UUID id, TaskTemplateRequest request, String userId);
    
    CustomResponse<Void> deleteTemplate(UUID id, String userId);
    
    CustomResponse<TaskTemplateResponse> getTemplate(UUID id, String userId);
    
    CustomResponse<Page<TaskTemplateResponse>> getTemplatesByUser(String userId, Pageable pageable);
    
    CustomResponse<List<TaskTemplateResponse>> getPublicTemplates();
    
    CustomResponse<Page<TaskTemplateResponse>> getTemplatesByCategory(TaskTemplate.TemplateCategory category, Pageable pageable);
    
    CustomResponse<List<TaskTemplateResponse>> getAvailableTemplatesForUser(String userId);
    
    CustomResponse<Page<TaskTemplateResponse>> searchTemplates(String userId, String searchTerm, Pageable pageable);
    
    CustomResponse<List<TaskTemplateResponse>> getTemplatesByProject(UUID projectId);
    
    CustomResponse<List<TaskTemplateResponse>> getMostUsedTemplates(int limit);
    
    CustomResponse<TaskTemplateResponse> duplicateTemplate(UUID id, String userId);
    
    CustomResponse<Void> incrementUsageCount(UUID templateId);
    
    CustomResponse<List<TaskTemplateResponse>> getRootTemplatesForUser(String userId);
    
    CustomResponse<List<TaskTemplateResponse>> getSubTaskTemplates(UUID parentTemplateId);
}
