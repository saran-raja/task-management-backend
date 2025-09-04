package com.example.taskmanagement.controller;

import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.response.TaskResponse;
import com.example.taskmanagement.response.CustomResponse;
// import com.example.taskmanagement.entity.User;
// import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;
import com.example.taskmanagement.security.UserPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;

import java.util.UUID;
import java.util.Set;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

/**
 * REST controller for managing tasks.
 * Provides endpoints for creating, retrieving, updating, and deleting tasks,
 * as well as searching and filtering tasks.
 */
@Tag(name = "Tasks", description = "Endpoints for task management operations")
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService taskService;
    private final com.example.taskmanagement.mapper.TaskMapper taskMapper;
    // private final UserRepository userRepository;

    @Operation(
        summary = "Create a new task",
        description = "Creates a new task with the provided details. The creator is automatically set to the authenticated user."
    )

    @PostMapping
    public ResponseEntity<CustomResponse<TaskResponse>> create(@Valid @RequestBody com.example.taskmanagement.dto.TaskRequest taskRequest) {
        // Get the authentication object from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        // Check if the principal is an instance of UserPrincipal
        if (!(authentication.getPrincipal() instanceof UserPrincipal)) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        
        // Cast the principal to UserPrincipal
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        
        // Get the user ID from the UserPrincipal
        String userId = userPrincipal.getUserId();
        
        // Convert TaskRequest to Task entity
        Task task = convertToTaskEntity(taskRequest);
            
        CustomResponse<Task> response = taskService.createTask(task, userId);
        TaskResponse taskResponse = taskMapper.toResponse(response.getData());
        CustomResponse<TaskResponse> enrichedResponse = CustomResponse.<TaskResponse>builder()
                .success(response.isSuccess())
                .status(response.getStatus())
                .message(response.getMessage())
                .data(taskResponse)
                .build();
        return ResponseEntity.status(response.getStatus()).body(enrichedResponse);
    }

    @Operation(
        summary = "List all tasks",
        description = "Retrieves a paginated list of tasks with optional filtering. " +
                    "Results can be filtered by status, priority, or assignee."
    )
    @GetMapping
    public ResponseEntity<CustomResponse<Page<TaskResponse>>> list(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(value = "page", defaultValue = "0") int page,
            
            @Parameter(description = "Number of items per page", example = "20")
            @RequestParam(value = "size", defaultValue = "20") int size,
            
            @Parameter(description = "Filter criteria (e.g., 'status:OPEN,priority:HIGH')", example = "status:OPEN")
            @RequestParam(value = "filter", required = false) String filter
    ) {
        Pageable pageable = PageRequest.of(page, size);
        CustomResponse<Page<Task>> response = taskService.listTasks(filter, pageable);
        Page<TaskResponse> enrichedPage = response.getData().map(taskMapper::toResponse);
        CustomResponse<Page<TaskResponse>> enrichedResponse = CustomResponse.<Page<TaskResponse>>builder()
                .success(response.isSuccess())
                .status(response.getStatus())
                .message(response.getMessage())
                .data(enrichedPage)
                .build();
        return ResponseEntity.status(response.getStatus()).body(enrichedResponse);
    }

    @Operation(
        summary = "Search tasks",
        description = "Performs a full-text search across task titles and descriptions. " +
                    "Results are returned in a paginated format."
    )
    @GetMapping("/search")
    public ResponseEntity<CustomResponse<Page<TaskResponse>>> search(
            @Parameter(description = "Search query string", required = true, example = "urgent meeting")
            @RequestParam("q") String query,
            
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(value = "page", defaultValue = "0") int page,
            
            @Parameter(description = "Number of items per page", example = "20")
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        CustomResponse<Page<Task>> response = taskService.searchTasks(query, pageable);
        Page<TaskResponse> enrichedPage = response.getData().map(taskMapper::toResponse);
        CustomResponse<Page<TaskResponse>> enrichedResponse = CustomResponse.<Page<TaskResponse>>builder()
                .success(response.isSuccess())
                .status(response.getStatus())
                .message(response.getMessage())
                .data(enrichedPage)
                .build();
        return ResponseEntity.status(response.getStatus()).body(enrichedResponse);
    }

    // Advanced filter endpoints
    @GetMapping("/filter/status")
    public ResponseEntity<CustomResponse<Page<Task>>> filterByStatus(
            @RequestParam("status") Task.Status status,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        CustomResponse<Page<Task>> response = taskService.filterByStatus(status, pageable);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/filter/priority")
    public ResponseEntity<CustomResponse<Page<Task>>> filterByPriority(
            @RequestParam("priority") Task.Priority priority,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        CustomResponse<Page<Task>> response = taskService.filterByPriority(priority, pageable);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/filter/assignee")
    public ResponseEntity<CustomResponse<Page<Task>>> filterByAssignee(
            @RequestParam("assigneeId") UUID assigneeId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        CustomResponse<Page<Task>> response = taskService.filterByAssignee(assigneeId, pageable);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/filter/project")
    public ResponseEntity<CustomResponse<Page<Task>>> filterByProject(
            @RequestParam("projectId") UUID projectId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        CustomResponse<Page<Task>> response = taskService.filterByProject(projectId, pageable);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/filter/tag")
    public ResponseEntity<CustomResponse<Page<Task>>> filterByTag(
            @RequestParam("tag") String tag,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        CustomResponse<Page<Task>> response = taskService.filterByTag(tag, pageable);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    // Template endpoints - must come before /{id} to avoid conflicts
    @PostMapping("/templates")
    public ResponseEntity<CustomResponse<Task>> createTemplate(@Valid @RequestBody Task template) {
        CustomResponse<Task> response = taskService.createTemplate(template);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/templates")
    public ResponseEntity<CustomResponse<Page<Task>>> listTemplates(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(value = "page", defaultValue = "0") int page,
            
            @Parameter(description = "Number of items per page", example = "20")
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        CustomResponse<Page<Task>> response = taskService.listTemplates(pageable);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping("/from-template/{templateId}")
    public ResponseEntity<CustomResponse<Task>> createTaskFromTemplate(
            @PathVariable UUID templateId, 
            @RequestBody(required = false) Task overrides
    ) {
        CustomResponse<Task> response = taskService.createTaskFromTemplate(templateId, overrides != null ? overrides : new Task());
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    // Generic /{id} endpoints - must come after specific routes to avoid conflicts
    @PreAuthorize("hasAuthority('TASK_VIEW_DETAIL') or hasAuthority('ROLE_ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<CustomResponse<TaskResponse>> get(@PathVariable UUID id) {
        CustomResponse<Task> response = taskService.getTask(id);
        TaskResponse taskResponse = taskMapper.toResponse(response.getData());
        CustomResponse<TaskResponse> enrichedResponse = CustomResponse.<TaskResponse>builder()
                .success(response.isSuccess())
                .status(response.getStatus())
                .message(response.getMessage())
                .data(taskResponse)
                .build();
        return ResponseEntity.status(response.getStatus()).body(enrichedResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomResponse<TaskResponse>> update(@PathVariable UUID id, @Valid @RequestBody com.example.taskmanagement.dto.TaskUpdateRequest taskUpdateRequest) {
        // Convert TaskUpdateRequest to Task entity for partial updates
        Task taskUpdate = convertToTaskUpdateEntity(taskUpdateRequest);
        CustomResponse<Task> response = taskService.updateTask(id, taskUpdate);
        TaskResponse taskResponse = taskMapper.toResponse(response.getData());
        CustomResponse<TaskResponse> enrichedResponse = CustomResponse.<TaskResponse>builder()
                .success(response.isSuccess())
                .status(response.getStatus())
                .message(response.getMessage())
                .data(taskResponse)
                .build();
        return ResponseEntity.status(response.getStatus()).body(enrichedResponse);
    }

    @Operation(
        summary = "Delete a task",
        description = "Deletes a task by its ID.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Task deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Task not found")
        }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<CustomResponse<Void>> delete(@PathVariable UUID id) {
        CustomResponse<Void> response = taskService.deleteTask(id);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<CustomResponse<TaskResponse>> patchStatus(@PathVariable UUID id, @RequestParam Task.Status status) {
        CustomResponse<Task> response = taskService.patchStatus(id, status);
        TaskResponse taskResponse = taskMapper.toResponse(response.getData());
        CustomResponse<TaskResponse> enrichedResponse = CustomResponse.<TaskResponse>builder()
                .success(response.isSuccess())
                .status(response.getStatus())
                .message(response.getMessage())
                .data(taskResponse)
                .build();
        return ResponseEntity.status(response.getStatus()).body(enrichedResponse);
    }
    
    @Operation(
        summary = "Update task assignee",
        description = "Updates the assignee of a specific task.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Task assignee updated successfully"),
            @ApiResponse(responseCode = "404", description = "Task not found")
        }
    )
    @PatchMapping("/{id}/assignee")
    public ResponseEntity<CustomResponse<TaskResponse>> updateTaskAssignee(
            @Parameter(description = "ID of the task to update", required = true)
            @PathVariable UUID id,
            
            @Parameter(description = "ID of the new assignee", required = true)
            @RequestParam UUID assigneeId
    ) {
        CustomResponse<Task> response = taskService.updateTaskAssignee(id, assigneeId);
        TaskResponse taskResponse = taskMapper.toResponse(response.getData());
        CustomResponse<TaskResponse> enrichedResponse = CustomResponse.<TaskResponse>builder()
                .success(response.isSuccess())
                .status(response.getStatus())
                .message(response.getMessage())
                .data(taskResponse)
                .build();
        return ResponseEntity.status(response.getStatus()).body(enrichedResponse);
    }

    @Operation(
        summary = "Update task assignees",
        description = "Updates multiple assignees for a specific task.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Task assignees updated successfully"),
            @ApiResponse(responseCode = "404", description = "Task not found")
        }
    )
    @PatchMapping("/{id}/assignees")
    public ResponseEntity<CustomResponse<TaskResponse>> updateTaskAssignees(
            @Parameter(description = "ID of the task to update", required = true)
            @PathVariable UUID id,
            
            @Parameter(description = "List of assignee IDs", required = true)
            @RequestBody java.util.List<com.example.taskmanagement.dto.AssigneeRequest> assignees
    ) {
        CustomResponse<Task> response = taskService.updateTaskAssignees(id, assignees);
        TaskResponse taskResponse = taskMapper.toResponse(response.getData());
        CustomResponse<TaskResponse> enrichedResponse = CustomResponse.<TaskResponse>builder()
                .success(response.isSuccess())
                .status(response.getStatus())
                .message(response.getMessage())
                .data(taskResponse)
                .build();
        return ResponseEntity.status(response.getStatus()).body(enrichedResponse);
    }

    @PostMapping("/{parentId}/subtasks")
    public ResponseEntity<CustomResponse<Task>> createSubTask(
            @PathVariable UUID parentId, 
            @Valid @RequestBody Task subTask
    ) {
        CustomResponse<Task> response = taskService.createSubTask(parentId, subTask);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/{parentId}/subtasks")
    public ResponseEntity<CustomResponse<Set<Task>>> listSubTasks(@PathVariable UUID parentId) {
        CustomResponse<Set<Task>> response = taskService.listSubTasks(parentId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping("/{taskId}/dependencies")
    public ResponseEntity<CustomResponse<Task>> addDependency(
            @PathVariable UUID taskId, 
            @RequestParam UUID dependencyId
    ) {
        CustomResponse<Task> response = taskService.addDependency(taskId, dependencyId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @DeleteMapping("/{taskId}/dependencies/{dependencyId}")
    public ResponseEntity<CustomResponse<Void>> removeDependency(
            @PathVariable UUID taskId, 
            @PathVariable UUID dependencyId
    ) {
        CustomResponse<Void> response = taskService.removeDependency(taskId, dependencyId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/{taskId}/dependencies")
    public ResponseEntity<CustomResponse<Set<Task>>> listDependencies(@PathVariable UUID taskId) {
        CustomResponse<Set<Task>> response = taskService.listDependencies(taskId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    /**
     * Helper method to convert TaskRequest DTO to Task entity
     */
    private Task convertToTaskEntity(com.example.taskmanagement.dto.TaskRequest taskRequest) {
        Task.TaskBuilder taskBuilder = Task.builder()
                .title(taskRequest.getTitle())
                .description(taskRequest.getDescription())
                .status(taskRequest.getStatus())
                .priority(taskRequest.getPriority())
                .dueDate(taskRequest.getDueDate())
                .estimatedHours(taskRequest.getEstimatedHours())
                .actualHours(taskRequest.getActualHours())
                .projectId(taskRequest.getProjectId())
                .tags(taskRequest.getTags())
                .attachments(taskRequest.getAttachments())
                .isTemplate(taskRequest.getIsTemplate() != null ? taskRequest.getIsTemplate() : false)
                .templateName(taskRequest.getTemplateName())
                .templateDescription(taskRequest.getTemplateDescription())
                .isRecurring(taskRequest.getIsRecurring() != null ? taskRequest.getIsRecurring() : false)
                .recurrencePattern(taskRequest.getRecurrencePattern())
                .recurrenceInterval(taskRequest.getRecurrenceInterval())
                .recurrenceEndDate(taskRequest.getRecurrenceEndDate());

        // Handle assignees - convert from DTO to UUID set
        if (taskRequest.getAssignees() != null && !taskRequest.getAssignees().isEmpty()) {
            Set<UUID> assigneeIds = taskRequest.getAssignees().stream()
                    .map(assignee -> assignee.getGuuid())
                    .collect(java.util.stream.Collectors.toSet());
            taskBuilder.assignees(assigneeIds);
            
            // Set the first assignee as assignedTo for backward compatibility
            taskBuilder.assignedTo(assigneeIds.iterator().next());
        } else if (taskRequest.getAssignedTo() != null) {
            // Handle single assignee for backward compatibility
            taskBuilder.assignedTo(taskRequest.getAssignedTo());
            taskBuilder.assignees(Set.of(taskRequest.getAssignedTo()));
        } else if (taskRequest.getAssigneeId() != null) {
            // Handle assigneeId field for backward compatibility
            taskBuilder.assignedTo(taskRequest.getAssigneeId());
            taskBuilder.assignees(Set.of(taskRequest.getAssigneeId()));
        }

        return taskBuilder.build();
    }

    /**
     * Helper method to convert TaskUpdateRequest DTO to Task entity for partial updates
     */
    private Task convertToTaskUpdateEntity(com.example.taskmanagement.dto.TaskUpdateRequest taskUpdateRequest) {
        Task.TaskBuilder taskBuilder = Task.builder();
        
        // Only set fields that are not null (partial update)
        if (taskUpdateRequest.getTitle() != null) {
            taskBuilder.title(taskUpdateRequest.getTitle());
        }
        if (taskUpdateRequest.getDescription() != null) {
            taskBuilder.description(taskUpdateRequest.getDescription());
        }
        if (taskUpdateRequest.getStatus() != null) {
            taskBuilder.status(taskUpdateRequest.getStatus());
        }
        if (taskUpdateRequest.getPriority() != null) {
            taskBuilder.priority(taskUpdateRequest.getPriority());
        }
        if (taskUpdateRequest.getDueDate() != null) {
            taskBuilder.dueDate(taskUpdateRequest.getDueDate());
        }
        if (taskUpdateRequest.getEstimatedHours() != null) {
            taskBuilder.estimatedHours(taskUpdateRequest.getEstimatedHours());
        }
        if (taskUpdateRequest.getActualHours() != null) {
            taskBuilder.actualHours(taskUpdateRequest.getActualHours());
        }
        if (taskUpdateRequest.getProjectId() != null) {
            taskBuilder.projectId(taskUpdateRequest.getProjectId());
        }
        if (taskUpdateRequest.getTags() != null) {
            taskBuilder.tags(taskUpdateRequest.getTags());
        }
        if (taskUpdateRequest.getAttachments() != null) {
            taskBuilder.attachments(taskUpdateRequest.getAttachments());
        }
        if (taskUpdateRequest.getIsTemplate() != null) {
            taskBuilder.isTemplate(taskUpdateRequest.getIsTemplate());
        }
        if (taskUpdateRequest.getTemplateName() != null) {
            taskBuilder.templateName(taskUpdateRequest.getTemplateName());
        }
        if (taskUpdateRequest.getTemplateDescription() != null) {
            taskBuilder.templateDescription(taskUpdateRequest.getTemplateDescription());
        }
        if (taskUpdateRequest.getIsRecurring() != null) {
            taskBuilder.isRecurring(taskUpdateRequest.getIsRecurring());
        }
        if (taskUpdateRequest.getRecurrencePattern() != null) {
            taskBuilder.recurrencePattern(taskUpdateRequest.getRecurrencePattern());
        }
        if (taskUpdateRequest.getRecurrenceInterval() != null) {
            taskBuilder.recurrenceInterval(taskUpdateRequest.getRecurrenceInterval());
        }
        if (taskUpdateRequest.getRecurrenceEndDate() != null) {
            taskBuilder.recurrenceEndDate(taskUpdateRequest.getRecurrenceEndDate());
        }

        // Handle assignees - convert from string list to UUID set
        if (taskUpdateRequest.getAssignees() != null && !taskUpdateRequest.getAssignees().isEmpty()) {
            Set<UUID> assigneeIds = taskUpdateRequest.getAssignees().stream()
                    .map(UUID::fromString)
                    .collect(java.util.stream.Collectors.toSet());
            taskBuilder.assignees(assigneeIds);
            
            // Set the first assignee as assignedTo for backward compatibility
            taskBuilder.assignedTo(assigneeIds.iterator().next());
        } else if (taskUpdateRequest.getAssignedTo() != null) {
            // Handle single assignee for backward compatibility
            taskBuilder.assignedTo(taskUpdateRequest.getAssignedTo());
            taskBuilder.assignees(Set.of(taskUpdateRequest.getAssignedTo()));
        } else if (taskUpdateRequest.getAssigneeId() != null) {
            // Handle assigneeId field for backward compatibility
            taskBuilder.assignedTo(taskUpdateRequest.getAssigneeId());
            taskBuilder.assignees(Set.of(taskUpdateRequest.getAssigneeId()));
        }

        return taskBuilder.build();
    }

}



