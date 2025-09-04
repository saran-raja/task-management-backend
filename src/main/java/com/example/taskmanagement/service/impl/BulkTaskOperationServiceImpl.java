package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.dto.BulkTaskOperationRequest;
import com.example.taskmanagement.dto.BulkTaskOperationResponse;
import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.service.BulkTaskOperationService;
import com.example.taskmanagement.service.NotificationService;
import com.example.taskmanagement.entity.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BulkTaskOperationServiceImpl implements BulkTaskOperationService {

    private final TaskRepository taskRepository;
    private final NotificationService notificationService;

    @Override
    public CustomResponse<BulkTaskOperationResponse> performBulkOperation(BulkTaskOperationRequest request, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            List<UUID> taskIds = request.getTaskIds();
            List<Task> tasks = taskRepository.findAllById(taskIds);
            
            List<UUID> successfulTaskIds = new ArrayList<>();
            List<BulkTaskOperationResponse.TaskOperationError> errors = new ArrayList<>();
            
            for (Task task : tasks) {
                try {
                    // Check permissions
                    if (!canUserModifyTask(task, userUuid)) {
                        errors.add(BulkTaskOperationResponse.TaskOperationError.builder()
                            .taskId(task.getId())
                            .error("Permission denied")
                            .reason("You don't have permission to modify this task")
                            .build());
                        continue;
                    }
                    
                    boolean modified = performOperation(task, request, userUuid);
                    
                    if (modified) {
                        task.setUpdatedAt(Instant.now());
                        taskRepository.save(task);
                        successfulTaskIds.add(task.getId());
                        
                        // Send notifications for certain operations
                        sendBulkOperationNotifications(task, request, userUuid);
                    }
                    
                } catch (Exception e) {
                    log.error("Error processing task {} in bulk operation", task.getId(), e);
                    errors.add(BulkTaskOperationResponse.TaskOperationError.builder()
                        .taskId(task.getId())
                        .error("Operation failed")
                        .reason(e.getMessage())
                        .build());
                }
            }
            
            // Handle missing tasks
            Set<UUID> foundTaskIds = tasks.stream().map(Task::getId).collect(Collectors.toSet());
            for (UUID taskId : taskIds) {
                if (!foundTaskIds.contains(taskId)) {
                    errors.add(BulkTaskOperationResponse.TaskOperationError.builder()
                        .taskId(taskId)
                        .error("Task not found")
                        .reason("Task does not exist or has been deleted")
                        .build());
                }
            }
            
            BulkTaskOperationResponse response = BulkTaskOperationResponse.builder()
                .totalRequested(taskIds.size())
                .successCount(successfulTaskIds.size())
                .failureCount(errors.size())
                .successfulTaskIds(successfulTaskIds)
                .errors(errors)
                .summary(generateSummary(request.getOperation(), successfulTaskIds.size(), errors.size()))
                .build();
            
            log.info("Bulk operation {} completed: {} successful, {} failed", 
                request.getOperation(), successfulTaskIds.size(), errors.size());
            
            return CustomResponse.success(response, "Bulk operation completed", HttpStatus.OK);
            
        } catch (Exception e) {
            log.error("Error performing bulk operation", e);
            return CustomResponse.error("Failed to perform bulk operation: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    private boolean performOperation(Task task, BulkTaskOperationRequest request, UUID userUuid) {
        boolean modified = false;
        
        switch (request.getOperation()) {
            case UPDATE_STATUS:
                if (request.getStatus() != null && !request.getStatus().equals(task.getStatus())) {
                    task.setStatus(request.getStatus());
                    modified = true;
                }
                break;
                
            case UPDATE_PRIORITY:
                if (request.getPriority() != null && !request.getPriority().equals(task.getPriority())) {
                    task.setPriority(request.getPriority());
                    modified = true;
                }
                break;
                
            case ASSIGN_TO:
                if (request.getAssignedTo() != null && !request.getAssignedTo().equals(task.getAssignedTo())) {
                    task.setAssignedTo(request.getAssignedTo());
                    // Also update assignees set
                    Set<UUID> assignees = task.getAssignees() != null ? new HashSet<>(task.getAssignees()) : new HashSet<>();
                    assignees.add(request.getAssignedTo());
                    task.setAssignees(assignees);
                    modified = true;
                }
                break;
                
            case ADD_ASSIGNEES:
                if (request.getAssigneeIds() != null && !request.getAssigneeIds().isEmpty()) {
                    Set<UUID> currentAssignees = task.getAssignees() != null ? new HashSet<>(task.getAssignees()) : new HashSet<>();
                    Set<UUID> newAssignees = new HashSet<>(request.getAssigneeIds());
                    if (currentAssignees.addAll(newAssignees)) {
                        task.setAssignees(currentAssignees);
                        // Update primary assignee if not set
                        if (task.getAssignedTo() == null && !newAssignees.isEmpty()) {
                            task.setAssignedTo(newAssignees.iterator().next());
                        }
                        modified = true;
                    }
                }
                break;
                
            case REMOVE_ASSIGNEES:
                if (request.getAssigneeIds() != null && !request.getAssigneeIds().isEmpty() && task.getAssignees() != null) {
                    Set<UUID> currentAssignees = new HashSet<>(task.getAssignees());
                    if (currentAssignees.removeAll(request.getAssigneeIds())) {
                        task.setAssignees(currentAssignees);
                        // Update primary assignee if it was removed
                        if (request.getAssigneeIds().contains(task.getAssignedTo())) {
                            task.setAssignedTo(currentAssignees.isEmpty() ? null : currentAssignees.iterator().next());
                        }
                        modified = true;
                    }
                }
                break;
                
            case UPDATE_PROJECT:
                if (request.getProjectId() != null && !request.getProjectId().equals(task.getProjectId())) {
                    task.setProjectId(request.getProjectId());
                    modified = true;
                }
                break;
                
            case ADD_TAGS:
                if (request.getTags() != null && !request.getTags().isEmpty()) {
                    Set<String> currentTags = task.getTags() != null ? new HashSet<>(task.getTags()) : new HashSet<>();
                    if (currentTags.addAll(request.getTags())) {
                        task.setTags(currentTags);
                        modified = true;
                    }
                }
                break;
                
            case REMOVE_TAGS:
                if (request.getTags() != null && !request.getTags().isEmpty() && task.getTags() != null) {
                    Set<String> currentTags = new HashSet<>(task.getTags());
                    if (currentTags.removeAll(request.getTags())) {
                        task.setTags(currentTags);
                        modified = true;
                    }
                }
                break;
                
            case UPDATE_DUE_DATE:
                if (request.getDueDate() != null && !request.getDueDate().equals(task.getDueDate())) {
                    task.setDueDate(request.getDueDate());
                    modified = true;
                }
                break;
                
            case UPDATE_ESTIMATED_HOURS:
                if (request.getEstimatedHours() != null && !request.getEstimatedHours().equals(task.getEstimatedHours())) {
                    task.setEstimatedHours(request.getEstimatedHours());
                    modified = true;
                }
                break;
                
            case DELETE:
                taskRepository.delete(task);
                modified = true;
                break;
                
            case ARCHIVE:
                // Assuming we have an archived status or field
                if (!Task.Status.CANCELLED.equals(task.getStatus())) {
                    task.setStatus(Task.Status.CANCELLED);
                    modified = true;
                }
                break;
                
            case DUPLICATE:
                duplicateTask(task, userUuid);
                modified = false; // Original task not modified
                break;
                
            case MOVE_TO_PROJECT:
                if (request.getTargetProjectId() != null && !request.getTargetProjectId().equals(task.getProjectId())) {
                    task.setProjectId(request.getTargetProjectId());
                    modified = true;
                }
                break;
        }
        
        return modified;
    }
    
    private void duplicateTask(Task originalTask, UUID userUuid) {
        Task duplicatedTask = Task.builder()
            .title(originalTask.getTitle() + " (Copy)")
            .description(originalTask.getDescription())
            .status(Task.Status.TODO)
            .priority(originalTask.getPriority())
            .dueDate(originalTask.getDueDate())
            .estimatedHours(originalTask.getEstimatedHours())
            .createdBy(userUuid)
            .assignedTo(originalTask.getAssignedTo())
            .assignees(originalTask.getAssignees())
            .projectId(originalTask.getProjectId())
            .tags(originalTask.getTags())
            .attachments(originalTask.getAttachments())
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();
            
        taskRepository.save(duplicatedTask);
    }
    
    private boolean canUserModifyTask(Task task, UUID userUuid) {
        // User can modify if they created the task or are assigned to it
        return userUuid.equals(task.getCreatedBy()) || 
               userUuid.equals(task.getAssignedTo()) ||
               (task.getAssignees() != null && task.getAssignees().contains(userUuid));
    }
    
    private void sendBulkOperationNotifications(Task task, BulkTaskOperationRequest request, UUID userUuid) {
        try {
            String operationMessage = getOperationMessage(request.getOperation(), task);
            
            // Notify assignees about the bulk operation
            Set<UUID> notificationRecipients = new HashSet<>();
            
            if (task.getAssignees() != null) {
                notificationRecipients.addAll(task.getAssignees());
            }
            if (task.getAssignedTo() != null) {
                notificationRecipients.add(task.getAssignedTo());
            }
            if (task.getCreatedBy() != null) {
                notificationRecipients.add(task.getCreatedBy());
            }
            
            // Don't notify the user who performed the operation
            notificationRecipients.remove(userUuid);
            
            for (UUID recipientId : notificationRecipients) {
                Notification notification = Notification.builder()
                    .userId(recipientId)
                    .message(operationMessage)
                    .type(Notification.NotificationType.TASK)
                    .relatedEntityId(task.getId())
                    .relatedEntityType(Notification.RelatedEntityType.TASK)
                    .createdAt(Instant.now())
                    .read(false)
                    .build();
                    
                notificationService.createNotification(notification);
            }
            
        } catch (Exception e) {
            log.error("Failed to send bulk operation notifications for task: {}", task.getId(), e);
        }
    }
    
    private String getOperationMessage(BulkTaskOperationRequest.BulkOperationType operation, Task task) {
        switch (operation) {
            case UPDATE_STATUS:
                return String.format("Task status updated to %s: %s", task.getStatus(), task.getTitle());
            case UPDATE_PRIORITY:
                return String.format("Task priority updated to %s: %s", task.getPriority(), task.getTitle());
            case ASSIGN_TO:
            case ADD_ASSIGNEES:
                return String.format("You were assigned to task: %s", task.getTitle());
            case UPDATE_PROJECT:
            case MOVE_TO_PROJECT:
                return String.format("Task moved to different project: %s", task.getTitle());
            default:
                return String.format("Task updated: %s", task.getTitle());
        }
    }
    
    private String generateSummary(BulkTaskOperationRequest.BulkOperationType operation, int successCount, int failureCount) {
        String operationName = operation.name().toLowerCase().replace("_", " ");
        StringBuilder summary = new StringBuilder();
        
        summary.append(String.format("Bulk %s operation completed. ", operationName));
        summary.append(String.format("%d tasks processed successfully", successCount));
        
        if (failureCount > 0) {
            summary.append(String.format(", %d tasks failed", failureCount));
        }
        
        summary.append(".");
        
        return summary.toString();
    }
}
