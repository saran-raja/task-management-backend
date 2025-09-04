package com.example.taskmanagement.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class TaskCommentResponse {
    private String id;
    private UUID taskId;
    private UUID authorId;
    private String authorName;
    private String authorEmail;
    private String authorAvatarUrl;
    private String content;
    private Instant createdAt;
    private Instant updatedAt;
}
