package com.example.taskmanagement.mapper;

import com.example.taskmanagement.response.UserResponse;
import org.springframework.beans.factory.annotation.Autowired;

import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.request.TaskRequest;
import com.example.taskmanagement.response.TaskResponse;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.stream.Collectors;

/**
 * Mapper for converting between Task entities and DTOs.
 */
@Component
public class TaskMapper {

    /**
     * Converts a TaskRequest to a new Task entity.
     */
    public static Task toEntity(TaskRequest request) {
        return Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus())
                .priority(request.getPriority())
                .dueDate(request.getDueDate())
                .estimatedHours(request.getEstimatedHours())
                .assignedTo(request.getAssignedTo())
                .projectId(request.getProjectId())
                .tags(request.getTags())
                .attachments(request.getAttachments())
                .isTemplate(request.getIsTemplate() != null ? request.getIsTemplate() : false)
                .templateName(request.getTemplateName())
                .templateDescription(request.getTemplateDescription())
                .isRecurring(request.getIsRecurring() != null ? request.getIsRecurring() : false)
                .recurrencePattern(request.getRecurrencePattern())
                .recurrenceInterval(request.getRecurrenceInterval())
                .recurrenceEndDate(request.getRecurrenceEndDate())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    /**
     * Converts a Task entity to a TaskResponse DTO.
     */
    @Autowired
    private com.example.taskmanagement.repository.UserRepository userRepository;

    public TaskResponse toResponse(Task task) {
        // Fetch createdBy user
        com.example.taskmanagement.entity.User createdByUser = null;
        if (task.getCreatedBy() != null) {
            createdByUser = userRepository.findById(task.getCreatedBy()).orElse(null);
        }
        // Fetch assignedTo user
        com.example.taskmanagement.entity.User assignedToUser = null;
        if (task.getAssignedTo() != null) {
            assignedToUser = userRepository.findById(task.getAssignedTo()).orElse(null);
        }
        
        // Fetch all assigned users for multiple assignees
        java.util.Set<UserResponse> assignedUsers = new java.util.HashSet<>();
        if (task.getAssignees() != null && !task.getAssignees().isEmpty()) {
            for (java.util.UUID assigneeId : task.getAssignees()) {
                com.example.taskmanagement.entity.User user = userRepository.findById(assigneeId).orElse(null);
                if (user != null) {
                    assignedUsers.add(UserResponse.builder()
                            .guuid(user.getGuuid() != null ? user.getGuuid().toString() : null)
                            .email(user.getEmail())
                            .username(user.getUsername())
                            .firstName(user.getFirstName())
                            .lastName(user.getLastName())
                            .build());
                }
            }
        }
        
        // Map to UserResponse (summary only)
        UserResponse createdByUserResp = (createdByUser != null) ? UserResponse.builder()
                .guuid(createdByUser.getGuuid() != null ? createdByUser.getGuuid().toString() : null)
                .email(createdByUser.getEmail())
                .username(createdByUser.getUsername())
                .build() : null;
        UserResponse assignedToUserResp = (assignedToUser != null) ? UserResponse.builder()
                .guuid(assignedToUser.getGuuid() != null ? assignedToUser.getGuuid().toString() : null)
                .email(assignedToUser.getEmail())
                .username(assignedToUser.getUsername())
                .build() : null;
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .dueDate(task.getDueDate())
                .estimatedHours(task.getEstimatedHours())
                .actualHours(task.getActualHours())
                .createdBy(task.getCreatedBy())
                .assignedTo(task.getAssignedTo())
                .createdByUser(createdByUserResp)
                .assignedToUser(assignedToUserResp)
                .assignees(task.getAssignees())
                .assignedUsers(assignedUsers)
                .projectId(task.getProjectId())
                .tags(task.getTags())
                .attachments(task.getAttachments())
                .isTemplate(task.getIsTemplate())
                .templateName(task.getTemplateName())
                .templateDescription(task.getTemplateDescription())
                .isRecurring(task.getIsRecurring())
                .recurrencePattern(task.getRecurrencePattern())
                .recurrenceInterval(task.getRecurrenceInterval())
                .recurrenceEndDate(task.getRecurrenceEndDate())
                .parentTaskId(task.getParentTask() != null ? task.getParentTask().getId() : null)
                .dependencyTaskIds(task.getDependencies() != null ? task.getDependencies().stream()
                        .map(Task::getId)
                        .collect(Collectors.toSet()) : null)
                .subTasks(task.getSubTasks() != null ? task.getSubTasks().stream()
                        .map(this::toResponse)
                        .collect(Collectors.toSet()) : null)
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }

    /**
     * Updates a Task entity from a TaskRequest.
     */
    public void updateEntityFromRequest(TaskRequest request, Task task) {
        if (request.getTitle() != null) {
            task.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }
        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }
        if (request.getEstimatedHours() != null) {
            task.setEstimatedHours(request.getEstimatedHours());
        }
        if (request.getAssignedTo() != null) {
            task.setAssignedTo(request.getAssignedTo());
        }
        if (request.getProjectId() != null) {
            task.setProjectId(request.getProjectId());
        }
        if (request.getTags() != null) {
            task.setTags(request.getTags());
        }
        if (request.getAttachments() != null) {
            task.setAttachments(request.getAttachments());
        }
        if (request.getIsTemplate() != null) {
            task.setIsTemplate(request.getIsTemplate());
        }
        if (request.getTemplateName() != null) {
            task.setTemplateName(request.getTemplateName());
        }
        if (request.getTemplateDescription() != null) {
            task.setTemplateDescription(request.getTemplateDescription());
        }
        if (request.getIsRecurring() != null) {
            task.setIsRecurring(request.getIsRecurring());
        }
        if (request.getRecurrencePattern() != null) {
            task.setRecurrencePattern(request.getRecurrencePattern());
        }
        if (request.getRecurrenceInterval() != null) {
            task.setRecurrenceInterval(request.getRecurrenceInterval());
        }
        if (request.getRecurrenceEndDate() != null) {
            task.setRecurrenceEndDate(request.getRecurrenceEndDate());
        }

        task.setUpdatedAt(Instant.now());
    }
}
