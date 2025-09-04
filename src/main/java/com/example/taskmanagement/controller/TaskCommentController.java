package com.example.taskmanagement.controller;

import com.example.taskmanagement.entity.TaskComment;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.response.TaskCommentResponse;
import com.example.taskmanagement.security.UserPrincipal;
import com.example.taskmanagement.service.TaskCommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing task comments.
 * Provides endpoints for adding, retrieving, updating, and deleting comments on tasks.
 */
@Tag(name = "Task Comments", description = "Endpoints for managing task comments")
@RestController
@RequestMapping("/api/tasks/{taskId}/comments")
@RequiredArgsConstructor
public class TaskCommentController {
    private final TaskCommentService commentService;

    @Operation(
        summary = "Add a comment to a task",
        description = "Adds a new comment to the specified task. The authenticated user is set as the comment author.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully added comment"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "404", description = "Task not found")
        }
    )
    @PostMapping
    public ResponseEntity<CustomResponse<TaskComment>> addComment(
            @Parameter(description = "ID of the task to comment on", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID taskId,
            
            @Parameter(description = "Comment details", required = true)
            @Valid @RequestBody TaskComment comment) {
        try {
            // Get the authenticated user's ID from the security context
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (!(principal instanceof UserPrincipal)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(CustomResponse.error("Authentication required", HttpStatus.UNAUTHORIZED));
            }
            
            String authorId = ((UserPrincipal) principal).getUserId();
            comment.setTaskId(taskId);
            CustomResponse<TaskComment> response = commentService.addComment(comment, authorId);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error("Failed to add comment: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    @Operation(
        summary = "List all comments for a task",
        description = "Retrieves all comments for the specified task, ordered by creation date (newest first).",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved comments"),
            @ApiResponse(responseCode = "404", description = "Task not found")
        }
    )
    @GetMapping
    public ResponseEntity<CustomResponse<List<TaskCommentResponse>>> list(
            @Parameter(description = "ID of the task to get comments for", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID taskId) {
        try {
            CustomResponse<List<TaskCommentResponse>> response = commentService.listComments(taskId);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error("Failed to retrieve comments: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    @Operation(
        summary = "Get a specific comment",
        description = "Retrieves a specific comment by its ID.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved comment"),
            @ApiResponse(responseCode = "404", description = "Comment or task not found")
        }
    )
    @GetMapping("/{commentId}")
    public ResponseEntity<CustomResponse<TaskComment>> get(
            @Parameter(description = "ID of the task that contains the comment", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID taskId,
            
            @Parameter(description = "ID of the comment to retrieve", required = true, example = "223e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID commentId) {
        try {
            CustomResponse<TaskComment> response = commentService.getComment(commentId);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error("Failed to retrieve comment: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    @Operation(
        summary = "Update a comment",
        description = "Updates the content of an existing comment. Only the comment author can update it.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully updated comment"),
            @ApiResponse(responseCode = "403", description = "Not authorized to update this comment"),
            @ApiResponse(responseCode = "404", description = "Comment not found")
        }
    )
    @PutMapping("/{commentId}")
    public ResponseEntity<CustomResponse<TaskComment>> update(
            @Parameter(description = "ID of the task that contains the comment", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID taskId,
            
            @Parameter(description = "ID of the comment to update", required = true, example = "223e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID commentId,
            
            @Parameter(description = "New content for the comment", required = true, example = "Updated comment text")
            @RequestBody String content) {
        try {
            String authorId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            CustomResponse<TaskComment> response = commentService.updateComment(commentId, content, authorId);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error("Failed to update comment: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    @Operation(
        summary = "Delete a comment",
        description = "Deletes a comment by its ID. Only the comment author can delete it.",
        responses = {
            @ApiResponse(responseCode = "204", description = "Successfully deleted comment"),
            @ApiResponse(responseCode = "403", description = "Not authorized to delete this comment"),
            @ApiResponse(responseCode = "404", description = "Comment not found")
        }
    )
    @DeleteMapping("/{commentId}")
    public ResponseEntity<CustomResponse<Void>> delete(
            @Parameter(description = "ID of the task that contains the comment", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID taskId,
            
            @Parameter(description = "ID of the comment to delete", required = true, example = "223e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID commentId) {
        try {
            String authorId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            CustomResponse<Void> response = commentService.deleteComment(commentId, authorId);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error("Failed to delete comment: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }
}
