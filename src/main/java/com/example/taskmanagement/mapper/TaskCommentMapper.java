package com.example.taskmanagement.mapper;

import com.example.taskmanagement.entity.TaskComment;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.request.TaskCommentRequest;
import com.example.taskmanagement.response.TaskCommentResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Mapper for converting between TaskComment entities and DTOs.
 */
@Component
public class TaskCommentMapper {

    /**
     * Converts a TaskCommentRequest to a new TaskComment entity.
     * Sets the current authenticated user as the author.
     */
    public TaskComment toEntity(TaskCommentRequest request) {
        // Get the current user ID from the security context
        UUID currentUserId = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
        
        TaskComment comment = new TaskComment();
        comment.setTaskId(request.getTaskId());
        comment.setAuthorId(currentUserId);
        comment.setContent(request.getContent());
        // createdDate and modifiedDate are automatically set by BaseEntity
        return comment;
    }

    /**
     * Converts a TaskComment entity to a TaskCommentResponse DTO.
     * Note: This method requires additional user service to fetch author details.
     */
    public TaskCommentResponse toResponse(TaskComment comment, User author) {
        return TaskCommentResponse.builder()
                .id(comment.getGuuid() != null ? comment.getGuuid().toString() : null)
                .taskId(comment.getTaskId())
                .authorId(comment.getAuthorId())
                .authorName(author != null ? 
                    (author.getFirstName() + " " + author.getLastName()).trim() : 
                    "Unknown User")
                .authorAvatarUrl(author != null ? author.getAvatarUrl() : null)
                .content(comment.getContent())
                .createdAt(comment.getCreatedDate())
                .updatedAt(comment.getModifiedDate())
                .build();
    }

    /**
     * Updates a TaskComment entity from a TaskCommentRequest.
     * Only updates the content and updatedAt fields.
     */
    public void updateEntityFromRequest(TaskCommentRequest request, TaskComment comment) {
        if (request.getContent() != null) {
            comment.setContent(request.getContent());
        }
        // modifiedDate is automatically updated by BaseEntity
    }
}
