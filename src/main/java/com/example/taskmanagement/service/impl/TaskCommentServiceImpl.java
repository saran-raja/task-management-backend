package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.entity.TaskComment;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.entity.Notification;
import com.example.taskmanagement.response.CustomResponse.ErrorResponse;
import com.example.taskmanagement.exception.ResourceNotFoundException;
import com.example.taskmanagement.repository.TaskCommentRepository;
import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.response.TaskCommentResponse;
import com.example.taskmanagement.service.TaskCommentService;
import com.example.taskmanagement.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskCommentServiceImpl implements TaskCommentService {
    private final TaskCommentRepository commentRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public CustomResponse<TaskComment> addComment(TaskComment comment, String authorId) {
        try {
            // Validate author ID format
            UUID authorUuid;
            try {
                authorUuid = UUID.fromString(authorId);
            } catch (IllegalArgumentException e) {
                return CustomResponse.<TaskComment>builder()
                    .success(false)
                    .status(HttpStatus.BAD_REQUEST.value())
                    .message("Invalid author ID format: " + e.getMessage())
                    .error(ErrorResponse.builder()
                        .errorCode("COMMENT-ERROR-INVALID-AUTHOR-ID")
                        .build())
                    .build();
            }
            
            // Set the author ID
            comment.setAuthorId(authorUuid);
            // createdDate and modifiedDate are automatically set by BaseEntity
            
            // Save the comment
            TaskComment savedComment = commentRepository.save(comment);
            
            // Send notifications to task assignees
            sendCommentNotifications(savedComment, authorUuid);
            
            return CustomResponse.<TaskComment>builder()
                .success(true)
                .status(HttpStatus.CREATED.value())
                .message("Comment added successfully")
                .data(savedComment)
                .build();
            
        } catch (Exception e) {
            return CustomResponse.<TaskComment>builder()
                .success(false)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("Failed to add comment: " + e.getMessage())
                .error(ErrorResponse.builder()
                    .errorCode("COMMENT-ADD-ERROR")
                    .build())
                .build();
        }
    }

    @Override
    public CustomResponse<List<TaskCommentResponse>> listComments(UUID taskId) {
        try {
            List<TaskComment> comments = commentRepository.findByTaskId(taskId);
            
            List<TaskCommentResponse> commentResponses = comments.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
            
            String message = commentResponses.isEmpty() ? 
                "No comments found for this task" : 
                "Comments retrieved successfully";
                
            return CustomResponse.success(
                commentResponses,
                message,
                HttpStatus.OK
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to retrieve comments: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    private TaskCommentResponse convertToResponse(TaskComment comment) {
        User author = userRepository.findById(comment.getAuthorId()).orElse(null);
        
        // Build proper author name, handling null/empty values
        String authorName = "Unknown User";
        if (author != null) {
            String firstName = author.getFirstName() != null ? author.getFirstName().trim() : "";
            String lastName = author.getLastName() != null ? author.getLastName().trim() : "";
            
            if (!firstName.isEmpty() && !lastName.isEmpty()) {
                authorName = firstName + " " + lastName;
            } else if (!firstName.isEmpty()) {
                authorName = firstName;
            } else if (!lastName.isEmpty()) {
                authorName = lastName;
            } else if (author.getUsername() != null && !author.getUsername().trim().isEmpty()) {
                authorName = author.getUsername();
            }
        }
        
        return TaskCommentResponse.builder()
            .id(comment.getGuuid().toString())
            .taskId(comment.getTaskId())
            .authorId(comment.getAuthorId())
            .authorName(authorName)
            .authorEmail(author != null ? author.getEmail() : "")
            .authorAvatarUrl(author != null ? author.getAvatarUrl() : null)
            .content(comment.getContent())
            .createdAt(comment.getCreatedDate())
            .updatedAt(comment.getModifiedDate())
            .build();
    }

    @Override
    public CustomResponse<TaskComment> getComment(UUID id) {
        try {
            TaskComment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + id));
                
            return CustomResponse.success(
                comment,
                "Comment retrieved successfully",
                HttpStatus.OK
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to retrieve comment: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @Override
    @Transactional
    public CustomResponse<TaskComment> updateComment(UUID id, String content, String authorId) {
        try {
            TaskComment comment = commentRepository.findByGuuid(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + id));
            
            // Check if the user is the author of the comment
            if (!comment.getAuthorId().equals(UUID.fromString(authorId))) {
                return CustomResponse.error(
                    "You are not authorized to update this comment",
                    HttpStatus.FORBIDDEN
                );
            }
            
            // Update the content
            comment.setContent(content);
            
            TaskComment updatedComment = commentRepository.save(comment);
            return CustomResponse.success(
                updatedComment,
                "Comment updated successfully",
                HttpStatus.OK
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND
            );
        } catch (IllegalArgumentException e) {
            return CustomResponse.error(
                "Invalid author ID format",
                HttpStatus.BAD_REQUEST
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to update comment: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @Override
    @Transactional
    public CustomResponse<Void> deleteComment(UUID id, String authorId) {
        try {
            UUID authorUUID = UUID.fromString(authorId);
            TaskComment comment = commentRepository.findByIdAndAuthorId(id, authorUUID)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found or unauthorized"));
                
            commentRepository.delete(comment);
            return CustomResponse.success(
                null,
                "Comment deleted successfully",
                HttpStatus.NO_CONTENT
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND
            );
        } catch (IllegalArgumentException e) {
            return CustomResponse.error(
                "Invalid author ID format",
                HttpStatus.BAD_REQUEST
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to delete comment: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    /**
     * Send comment notifications to all task assignees
     */
    private void sendCommentNotifications(TaskComment comment, UUID commentAuthorId) {
        try {
            // Get the task to find assignees
            Task task = taskRepository.findById(comment.getTaskId()).orElse(null);
            if (task == null) {
                log.warn("Task not found for comment notification: {}", comment.getTaskId());
                return;
            }

            // Get comment author details
            User commentAuthor = userRepository.findById(commentAuthorId).orElse(null);
            if (commentAuthor == null) {
                log.warn("Comment author not found: {}", commentAuthorId);
                return;
            }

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

            // Also notify task creator if they're not the comment author
            if (task.getCreatedBy() != null && !task.getCreatedBy().equals(commentAuthorId)) {
                assigneeIds.add(task.getCreatedBy());
            }

            // Send notification to each unique assignee/stakeholder
            for (UUID assigneeId : assigneeIds) {
                // Don't send notification to the person who added the comment
                if (assigneeId.equals(commentAuthorId)) {
                    continue;
                }
                
                User assignee = userRepository.findById(assigneeId).orElse(null);
                
                if (assignee != null) {
                    String authorName = getDisplayName(commentAuthor);
                    
                    Notification notification = Notification.builder()
                        .userId(assignee.getGuuid())
                        .message(String.format("%s commented on task: %s", 
                            authorName, 
                            task.getTitle()))
                        .type(Notification.NotificationType.TASK)
                        .relatedEntityId(task.getId())
                        .relatedEntityType(Notification.RelatedEntityType.TASK)
                        .createdAt(Instant.now())
                        .read(false)
                        .build();
                        
                    notificationService.createNotification(notification);
                    log.info("Comment notification sent to user: {} for task: {}", assignee.getGuuid(), task.getTitle());
                }
            }
        } catch (Exception notificationError) {
            log.error("Failed to send comment notifications for task: {}", comment.getTaskId(), notificationError);
            // Don't fail the main operation if notification fails
        }
    }

    /**
     * Get display name for a user
     */
    private String getDisplayName(User user) {
        if (user.getFirstName() != null && user.getLastName() != null) {
            return user.getFirstName() + " " + user.getLastName();
        } else if (user.getFirstName() != null) {
            return user.getFirstName();
        } else if (user.getLastName() != null) {
            return user.getLastName();
        } else if (user.getUsername() != null) {
            return user.getUsername();
        }
        return "Unknown User";
    }
}
