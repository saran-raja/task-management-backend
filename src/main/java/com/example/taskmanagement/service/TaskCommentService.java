package com.example.taskmanagement.service;

import com.example.taskmanagement.entity.TaskComment;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.response.TaskCommentResponse;
 
import java.util.List;
import java.util.UUID;

public interface TaskCommentService {
    CustomResponse<TaskComment> addComment(TaskComment comment, String authorId);
    CustomResponse<List<TaskCommentResponse>> listComments(UUID taskId);
    CustomResponse<TaskComment> getComment(UUID id);
    CustomResponse<TaskComment> updateComment(UUID id, String content, String authorId);
    CustomResponse<Void> deleteComment(UUID id, String authorId);
}
