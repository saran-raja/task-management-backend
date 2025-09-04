package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.entity.Notification;
import com.example.taskmanagement.exception.ResourceNotFoundException;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.service.TaskService;
import com.example.taskmanagement.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.example.taskmanagement.constants.ApiConstants;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.Collections;
import java.util.UUID;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskServiceImpl implements TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Override
    public CustomResponse<Task> createTask(Task task, String createdByUserId) {
        task.setId(null);
        task.setCreatedBy(UUID.fromString(createdByUserId));
        task.setCreatedAt(Instant.now());
        task.setUpdatedAt(Instant.now());
        
        // Keep assignedTo as null if not explicitly set - allows unassigned tasks
        
        Task savedTask = taskRepository.save(task);
        
        // Send notifications to all assigned users
        sendTaskAssignmentNotifications(savedTask, UUID.fromString(createdByUserId));
        
        return CustomResponse.success(
            savedTask,
            ApiConstants.TASK_CREATED_M,
            HttpStatus.CREATED,
            ApiConstants.TASK_CREATED_C
        );
    }

    @Override
    public CustomResponse<Page<Task>> listTasks(String filter, Pageable pageable) {
        try {
            Page<Task> tasks;
            // Simple filter on title/description
            if (filter != null && !filter.isEmpty()) {
                tasks = taskRepository.searchByText(filter, pageable);
            } else {
                tasks = taskRepository.findAll(pageable);
            }
            return CustomResponse.success(
                tasks,
                tasks.isEmpty() ? ApiConstants.TASK_NOT_FOUND_M : ApiConstants.COMMON_SUCCESS_M,
                HttpStatus.OK,
                tasks.isEmpty() ? ApiConstants.TASK_NOT_FOUND_C : ApiConstants.COMMON_SUCCESS_C
            );
        } catch (Exception e) {
            return CustomResponse.error(
                String.format("Failed to retrieve tasks: %s", e.getMessage()),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{ApiConstants.COMMON_NOT_FOUND_C}
            );
        }
    }

    @Override
    public CustomResponse<Page<Task>> searchTasks(String query, Pageable pageable) {
        try {
            Page<Task> tasks = taskRepository.searchByText(query, pageable);
            return CustomResponse.success(
                tasks,
                tasks.isEmpty() ? ApiConstants.TASK_NOT_FOUND_M : ApiConstants.COMMON_SUCCESS_M,
                HttpStatus.OK,
                tasks.isEmpty() ? ApiConstants.TASK_NOT_FOUND_C : ApiConstants.COMMON_SUCCESS_C
            );
        } catch (Exception e) {
            return CustomResponse.error(
                String.format("Search failed: %s", e.getMessage()),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{ApiConstants.COMMON_NOT_FOUND_C}
            );
        }
    }

    @Override
    public CustomResponse<Page<Task>> filterByStatus(Task.Status status, Pageable pageable) {
        try {
            Page<Task> tasks = taskRepository.findByStatus(status, pageable);
            return CustomResponse.success(
                tasks,
                tasks.isEmpty() ? String.format("No tasks found with status: %s", status) : "Tasks filtered by status",
                HttpStatus.OK,
                tasks.isEmpty() ? ApiConstants.TASK_NOT_FOUND_C : ApiConstants.COMMON_SUCCESS_C
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to filter by status: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK-ERR-005"}
            );
        }
    }

    @Override
    public CustomResponse<Page<Task>> filterByPriority(Task.Priority priority, Pageable pageable) {
        try {
            Page<Task> tasks = taskRepository.findByPriority(priority, pageable);
            return CustomResponse.success(
                tasks,
                tasks.isEmpty() ? String.format("No tasks found with priority: %s", priority) : "Tasks filtered by priority",
                HttpStatus.OK,
                tasks.isEmpty() ? ApiConstants.COMMON_NOT_FOUND_C : "TASK-SUCC-005"
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to filter by priority: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK-ERR-006"}
            );
        }
    }

    @Override
    public CustomResponse<Page<Task>> filterByAssignee(UUID assigneeId, Pageable pageable) {
        try {
            Page<Task> tasks = taskRepository.findByAssignedTo(assigneeId, pageable);
            return CustomResponse.success(
                tasks,
                tasks.isEmpty() ? "No tasks found for this assignee" : "Tasks filtered by assignee",
                HttpStatus.OK,
                tasks.isEmpty() ? ApiConstants.COMMON_NOT_FOUND_C : "TASK-SUCC-006"
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to filter by assignee: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK-ERR-007"}
            );
        }
    }

    @Override
    public CustomResponse<Page<Task>> filterByProject(UUID projectId, Pageable pageable) {
        try {
            Page<Task> tasks = taskRepository.findByProjectId(projectId, pageable);
            return CustomResponse.success(
                tasks,
                tasks.isEmpty() ? "No tasks found for this project" : "Tasks filtered by project",
                HttpStatus.OK,
                tasks.isEmpty() ? ApiConstants.COMMON_NOT_FOUND_C : "TASK-SUCC-007"
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to filter by project: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK-ERR-008"}
            );
        }
    }

    @Override
    public CustomResponse<Page<Task>> filterByTag(String tag, Pageable pageable) {
        try {
            Page<Task> tasks = taskRepository.findByTagsContaining(tag, pageable);
            return CustomResponse.success(
                tasks,
                tasks.isEmpty() ? String.format("No tasks found with tag: %s", tag) : "Tasks filtered by tag",
                HttpStatus.OK,
                tasks.isEmpty() ? ApiConstants.COMMON_NOT_FOUND_C : "TASK-SUCC-008"
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to filter by tag: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK-ERR-009"}
            );
        }
    }

    @Override
    public CustomResponse<Task> getTask(UUID id) {
        try {
            Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
            return CustomResponse.success(
                task,
                "Task retrieved successfully",
                HttpStatus.OK,
                "TASK-SUCC-009"
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND,
                new String[]{ApiConstants.TASK_NOT_FOUND_C}
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to retrieve task: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK-ERR-010"}
            );
        }
    }

    @Override
    public CustomResponse<Task> updateTask(UUID id, Task updated) {
        try {
            Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
            
            String oldStatus = existingTask.getStatus() != null ? existingTask.getStatus().toString() : null;
            String newStatus = updated.getStatus() != null ? updated.getStatus().toString() : null;
            
            updated.setId(id);
            updated.setCreatedAt(existingTask.getCreatedAt());
            updated.setUpdatedAt(Instant.now());
            
            Task savedTask = taskRepository.save(updated);
            
            // Trigger notification for status change
            if (oldStatus != null && newStatus != null && !oldStatus.equals(newStatus) && savedTask.getAssignedTo() != null) {
                try {
                    Notification notification = Notification.builder()
                        .userId(savedTask.getAssignedTo())
                        .message(String.format("Task '%s' status changed from %s to %s", 
                            savedTask.getTitle(), oldStatus, newStatus))
                        .type(Notification.NotificationType.TASK)
                        .relatedEntityId(savedTask.getId())
                        .relatedEntityType(Notification.RelatedEntityType.TASK)
                        .createdAt(Instant.now())
                        .read(false)
                        .build();
                        
                    notificationService.createNotification(notification);
                    log.info("Task status change notification sent for task: {}", savedTask.getId());
                } catch (Exception notificationError) {
                    log.error("Failed to send task status change notification", notificationError);
                    // Don't fail the main operation if notification fails
                }
            }
            
            return CustomResponse.success(
                savedTask,
                ApiConstants.TASK_UPDATED_M,
                HttpStatus.OK,
                ApiConstants.TASK_UPDATED_C
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND,
                new String[]{ApiConstants.TASK_NOT_FOUND_C}
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to update task: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK-ERR-011"}
            );
        }
    }

    @Override
    public CustomResponse<Void> deleteTask(UUID id) {
        try {
            if (!taskRepository.existsById(id)) {
                throw new ResourceNotFoundException("Task not found with id: " + id);
            }
            taskRepository.deleteById(id);
            return CustomResponse.success(
                null,
                "Task deleted successfully",
                HttpStatus.NO_CONTENT,
                "TASK-SUCC-010"
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND,
                new String[]{ApiConstants.TASK_NOT_FOUND_C}
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to delete task: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK-ERR-012"}
            );
        }
    }

    @Override
    public CustomResponse<Task> patchStatus(UUID id, Task.Status status) {
        try {
            Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
            
            task.setStatus(status);
            task.setUpdatedAt(Instant.now());
            
            Task updatedTask = taskRepository.save(task);
            return CustomResponse.success(
                updatedTask,
                "Task status updated successfully",
                HttpStatus.OK,
                "TASK-SUCC-011"
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND,
                new String[]{ApiConstants.TASK_NOT_FOUND_C}
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to update task status: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK-ERR-013"}
            );
        }
    }

    @Override
    public CustomResponse<Task> createSubTask(UUID parentId, Task subTask) {
        try {
            Task parent = taskRepository.findById(parentId)
                .orElseThrow(() -> new ResourceNotFoundException("Parent task not found with id: " + parentId));
                
            subTask.setId(null);
            subTask.setParentTask(parent);
            subTask.setCreatedAt(Instant.now());
            subTask.setUpdatedAt(Instant.now());
            
            Task savedSubTask = taskRepository.save(subTask);
            return CustomResponse.success(
                savedSubTask,
                "Subtask created successfully",
                HttpStatus.CREATED,
                "TASK-SUCC-012"
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND,
                new String[]{ApiConstants.TASK_NOT_FOUND_C}
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to create subtask: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK-ERR-014"}
            );
        }
    }

    @Override
    public CustomResponse<java.util.Set<Task>> listSubTasks(UUID parentId) {
        try {
            Task parent = taskRepository.findById(parentId)
                .orElseThrow(() -> new ResourceNotFoundException("Parent task not found with id: " + parentId));
                
            boolean hasSubtasks = parent.getSubTasks() != null && !parent.getSubTasks().isEmpty();
            return CustomResponse.success(
                hasSubtasks ? parent.getSubTasks() : Collections.emptySet(),
                hasSubtasks ? "Subtasks retrieved successfully" : "No subtasks found",
                HttpStatus.OK,
                hasSubtasks ? "TASK-SUCC-013" : ApiConstants.COMMON_NOT_FOUND_C
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND,
                new String[]{ApiConstants.TASK_NOT_FOUND_C}
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to list subtasks: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK-ERR-015"}
            );
        }
    }

    @Override
    public CustomResponse<Task> addDependency(UUID taskId, UUID dependsOnId) {
        try {
            if (taskId.equals(dependsOnId)) {
                return CustomResponse.error(
                    "A task cannot depend on itself",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"TASK-ERR-016"}
                );
            }
            
            Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
                
            Task dependsOn = taskRepository.findById(dependsOnId)
                .orElseThrow(() -> new ResourceNotFoundException("Dependency task not found with id: " + dependsOnId));
                
            if (task.getDependencies() == null) {
                task.setDependencies(new java.util.HashSet<>());
            }
            
            if (task.getDependencies().contains(dependsOn)) {
                return CustomResponse.error(
                    "Dependency already exists",
                    HttpStatus.CONFLICT,
                    new String[]{"TASK-ERR-017"}
                );
            }
            
            task.getDependencies().add(dependsOn);
            Task updatedTask = taskRepository.save(task);
            
            return CustomResponse.success(
                updatedTask,
                "Task dependency added successfully",
                HttpStatus.CREATED,
                "TASK-SUCC-014"
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND,
                new String[]{ApiConstants.TASK_NOT_FOUND_C}
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to add dependency: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK-ERR-018"}
            );
        }
    }

    @Override
    public CustomResponse<Void> removeDependency(UUID taskId, UUID dependsOnId) {
        try {
            Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
                
            Task dependsOn = taskRepository.findById(dependsOnId)
                .orElseThrow(() -> new ResourceNotFoundException("Dependency task not found with id: " + dependsOnId));
            
            if (task.getDependencies() == null || !task.getDependencies().contains(dependsOn)) {
                return CustomResponse.error(
                    "Dependency not found",
                    HttpStatus.NOT_FOUND,
                    new String[]{"TASK-ERR-019"}
                );
            }
            
            task.getDependencies().remove(dependsOn);
            taskRepository.save(task);
            
            return CustomResponse.success(
                null,
                "Dependency removed successfully",
                HttpStatus.NO_CONTENT,
                "TASK-SUCC-015"
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND,
                new String[]{ApiConstants.TASK_NOT_FOUND_C}
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to remove dependency: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK-ERR-020"}
            );
        }
    }

    @Override
    public CustomResponse<java.util.Set<Task>> listDependencies(UUID taskId) {
        try {
            Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
                
            boolean hasDependencies = task.getDependencies() != null && !task.getDependencies().isEmpty();
            return CustomResponse.success(
                hasDependencies ? task.getDependencies() : Collections.emptySet(),
                hasDependencies ? "Task dependencies retrieved successfully" : "No dependencies found for this task",
                HttpStatus.OK,
                hasDependencies ? "TASK-SUCC-016" : ApiConstants.COMMON_NOT_FOUND_C
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND,
                new String[]{ApiConstants.TASK_NOT_FOUND_C}
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to list dependencies: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK-ERR-021"}
            );
        }
    }

    @Override
    public CustomResponse<Task> createTemplate(Task template) {
        try {
            // Get the current authenticated user
            String currentUserId = getCurrentUserId();
            
            template.setId(null);
            template.setIsTemplate(true);
            template.setCreatedAt(Instant.now());
            template.setUpdatedAt(Instant.now());
            template.setCreatedBy(UUID.fromString(currentUserId));
            
            Task savedTemplate = taskRepository.save(template);
            return CustomResponse.success(
                savedTemplate,
                "Task template created successfully",
                HttpStatus.CREATED,
                "TASK-SUCC-017"
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to create task template: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK-ERR-022"}
            );
        }
    }

    @Override
    public CustomResponse<Page<Task>> listTemplates(Pageable pageable) {
        try {
            Page<Task> templates = taskRepository.findByIsTemplateTrue(pageable);
            boolean hasTemplates = !templates.isEmpty();
            return CustomResponse.success(
                templates,
                hasTemplates ? "Task templates retrieved successfully" : "No task templates found",
                HttpStatus.OK,
                hasTemplates ? "TASK-SUCC-018" : ApiConstants.COMMON_NOT_FOUND_C
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to list task templates: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK-ERR-023"}
            );
        }
    }

    @Override
    public CustomResponse<Task> createTaskFromTemplate(UUID templateId, Task overrides) {
        try {
            Task template = taskRepository.findById(templateId)
                .orElseThrow(() -> new ResourceNotFoundException("Template not found with id: " + templateId));
                
            if (!template.getIsTemplate()) {
                return CustomResponse.error(
                    "The specified task is not a template",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"TASK-ERR-024"}
                );
            }
            
            // Initialize with null check
            if (overrides == null) {
                overrides = new Task();
            }
            
            Task newTask = new Task();
            // Copy template properties to new task
            newTask.setTitle(overrides.getTitle() != null ? overrides.getTitle() : template.getTitle());
            newTask.setDescription(overrides.getDescription() != null ? overrides.getDescription() : template.getDescription());
            newTask.setStatus(overrides.getStatus() != null ? overrides.getStatus() : Task.Status.TODO);
            newTask.setPriority(overrides.getPriority() != null ? overrides.getPriority() : template.getPriority());
            newTask.setDueDate(overrides.getDueDate() != null ? overrides.getDueDate() : template.getDueDate());
            newTask.setEstimatedHours(overrides.getEstimatedHours() != null ? overrides.getEstimatedHours() : template.getEstimatedHours());
            newTask.setActualHours(overrides.getActualHours() != null ? overrides.getActualHours() : template.getActualHours());
            newTask.setCreatedBy(overrides.getCreatedBy() != null ? overrides.getCreatedBy() : template.getCreatedBy());
            newTask.setAssignedTo(overrides.getAssignedTo() != null ? overrides.getAssignedTo() : template.getAssignedTo());
            newTask.setProjectId(overrides.getProjectId() != null ? overrides.getProjectId() : template.getProjectId());
            newTask.setTags(overrides.getTags() != null ? overrides.getTags() : template.getTags());
            newTask.setAttachments(overrides.getAttachments() != null ? overrides.getAttachments() : template.getAttachments());
            
            // Recurrence fields
            newTask.setIsRecurring(overrides.getIsRecurring() != null ? overrides.getIsRecurring() : template.getIsRecurring());
            newTask.setRecurrencePattern(overrides.getRecurrencePattern() != null ? overrides.getRecurrencePattern() : template.getRecurrencePattern());
            newTask.setRecurrenceInterval(overrides.getRecurrenceInterval() != null ? overrides.getRecurrenceInterval() : template.getRecurrenceInterval());
            newTask.setRecurrenceEndDate(overrides.getRecurrenceEndDate() != null ? overrides.getRecurrenceEndDate() : template.getRecurrenceEndDate());
            
            // Set template-related fields
            newTask.setIsTemplate(false);
            newTask.setTemplateName(template.getTemplateName());
            newTask.setTemplateDescription(null);
            
            // Set timestamps
            newTask.setCreatedAt(Instant.now());
            newTask.setUpdatedAt(Instant.now());
            
            Task savedTask = taskRepository.save(newTask);
            return CustomResponse.success(
                savedTask,
                "Task created from template successfully",
                HttpStatus.CREATED,
                "TASK-SUCC-019"
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND,
                new String[]{ApiConstants.TASK_NOT_FOUND_C}
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to create task from template: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK-ERR-025"}
            );
        }
    }

    @Override
    @Transactional
    public CustomResponse<Task> updateTaskAssignee(UUID taskId, UUID assigneeId) {
        try {
            Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
            
            UUID previousAssigneeId = task.getAssignedTo();
            task.setAssignedTo(assigneeId);
            task.setUpdatedAt(Instant.now());
            Task updatedTask = taskRepository.save(task);
            
            // Send notification for new assignee using centralized method
            if (assigneeId != null && !assigneeId.equals(previousAssigneeId)) {
                sendTaskAssignmentNotifications(updatedTask, task.getCreatedBy());
            }
            
            return CustomResponse.success(
                updatedTask,
                "Task assignee updated successfully",
                HttpStatus.OK,
                "TASK_ASSIGNEE_UPDATED"
            );
        } catch (ResourceNotFoundException e) {
            log.error("Task not found: {}", taskId, e);
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND,
                new String[]{"TASK_NOT_FOUND"}
            );
        } catch (Exception e) {
            log.error("Error updating task assignee: {}", e.getMessage(), e);
            return CustomResponse.error(
                "Failed to update task assignee: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK_UPDATE_ERROR"}
            );
        }
    }

    @Override
    @Transactional
    public CustomResponse<Task> updateTaskAssignees(UUID taskId, java.util.List<com.example.taskmanagement.dto.AssigneeRequest> assignees) {
        try {
            Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
            
            // Convert assignee requests to UUID set
            java.util.Set<UUID> assigneeIds = assignees.stream()
                .map(assignee -> assignee.getGuuid())
                .collect(java.util.stream.Collectors.toSet());
            
            // Update assignees
            task.setAssignees(assigneeIds);
            
            // Set the first assignee as the primary assignedTo for backward compatibility
            if (!assigneeIds.isEmpty()) {
                task.setAssignedTo(assigneeIds.iterator().next());
            } else {
                task.setAssignedTo(null);
            }
            
            task.setUpdatedAt(Instant.now());
            Task updatedTask = taskRepository.save(task);
            
            // Send notifications to all new assignees using the centralized method
            sendTaskAssignmentNotifications(updatedTask, task.getCreatedBy());
            
            return CustomResponse.success(
                updatedTask,
                "Task assignees updated successfully",
                HttpStatus.OK,
                "TASK_ASSIGNEES_UPDATED"
            );
        } catch (ResourceNotFoundException e) {
            log.error("Task not found: {}", taskId, e);
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND,
                new String[]{"TASK_NOT_FOUND"}
            );
        } catch (Exception e) {
            log.error("Error updating task assignees: {}", e.getMessage(), e);
            return CustomResponse.error(
                "Failed to update task assignees: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"TASK_UPDATE_ERROR"}
            );
        }
    }

    /**
     * Send task assignment notifications to all assigned users
     */
    private void sendTaskAssignmentNotifications(Task task, UUID assignerId) {
        try {
            User assigner = userRepository.findById(assignerId).orElse(null);
            
            // Get all assignee IDs (both single and multiple)
            java.util.Set<UUID> assigneeIds = new java.util.HashSet<>();
            
            // Add multiple assignees if present
            if (task.getAssignees() != null && !task.getAssignees().isEmpty()) {
                assigneeIds.addAll(task.getAssignees());
            }
            
            // Add single assignee if present (for backward compatibility)
            if (task.getAssignedTo() != null) {
                assigneeIds.add(task.getAssignedTo());
            }
            
            // Send notification to each unique assignee
            for (UUID assigneeId : assigneeIds) {
                // Don't send notification to the person who assigned the task
                if (assigneeId.equals(assignerId)) {
                    continue;
                }
                
                User assignee = userRepository.findById(assigneeId).orElse(null);
                
                if (assignee != null && assigner != null) {
                    Notification notification = Notification.builder()
                        .userId(assignee.getGuuid())
                        .message(String.format("You have been assigned to task: %s by %s %s", 
                            task.getTitle(), 
                            assigner.getFirstName() != null ? assigner.getFirstName() : assigner.getUsername(), 
                            assigner.getLastName() != null ? assigner.getLastName() : ""))
                        .type(Notification.NotificationType.TASK)
                        .relatedEntityId(task.getId())
                        .relatedEntityType(Notification.RelatedEntityType.TASK)
                        .createdAt(Instant.now())
                        .read(false)
                        .build();
                        
                    notificationService.createNotification(notification);
                    log.info("Task assignment notification sent to user: {} for task: {}", assignee.getGuuid(), task.getTitle());
                }
            }
        } catch (Exception notificationError) {
            log.error("Failed to send task assignment notifications for task: {}", task.getTitle(), notificationError);
            // Don't fail the main operation if notification fails
        }
    }

    /**
     * Get the current authenticated user's ID from the security context
     */
    private String getCurrentUserId() {
        return (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}



