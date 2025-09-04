package com.example.taskmanagement.service;

import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.response.CustomResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.UUID;

public interface TaskService {
    CustomResponse<Task> createTask(Task task, String createdByUserId);
    CustomResponse<Page<Task>> listTasks(String filter, Pageable pageable);
    CustomResponse<Page<Task>> searchTasks(String query, Pageable pageable);
    CustomResponse<Page<Task>> filterByStatus(Task.Status status, Pageable pageable);
    CustomResponse<Page<Task>> filterByPriority(Task.Priority priority, Pageable pageable);
    CustomResponse<Page<Task>> filterByAssignee(UUID assigneeId, Pageable pageable);
    CustomResponse<Page<Task>> filterByProject(UUID projectId, Pageable pageable);
    CustomResponse<Page<Task>> filterByTag(String tag, Pageable pageable);
    CustomResponse<Task> getTask(UUID id);
    CustomResponse<Task> updateTask(UUID id, Task task);
    CustomResponse<Void> deleteTask(UUID id);
    CustomResponse<Task> patchStatus(UUID id, Task.Status status);

    CustomResponse<Task> createSubTask(UUID parentId, Task subTask);
    CustomResponse<java.util.Set<Task>> listSubTasks(UUID parentId);

    CustomResponse<Task> addDependency(UUID taskId, UUID dependsOnId);
    CustomResponse<Void> removeDependency(UUID taskId, UUID dependsOnId);
    CustomResponse<java.util.Set<Task>> listDependencies(UUID taskId);

    CustomResponse<Task> createTemplate(Task template);
    CustomResponse<Page<Task>> listTemplates(Pageable pageable);
    CustomResponse<Task> createTaskFromTemplate(UUID templateId, Task overrides);
    
    /**
     * Updates the assignee of a task
     * @param taskId The ID of the task to update
     * @param assigneeId The ID of the new assignee
     * @return The updated task
     */
    CustomResponse<Task> updateTaskAssignee(UUID taskId, UUID assigneeId);
    
    /**
     * Updates multiple assignees of a task
     * @param taskId The ID of the task to update
     * @param assignees The list of assignees to set
     * @return The updated task
     */
    CustomResponse<Task> updateTaskAssignees(UUID taskId, java.util.List<com.example.taskmanagement.dto.AssigneeRequest> assignees);
}



