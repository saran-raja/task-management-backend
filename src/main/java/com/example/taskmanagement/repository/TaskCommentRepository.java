package com.example.taskmanagement.repository;

import com.example.taskmanagement.entity.TaskComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskCommentRepository extends JpaRepository<TaskComment, UUID> {
    List<TaskComment> findByTaskId(UUID taskId);
    
    @Query("SELECT c FROM TaskComment c WHERE c.id = :id AND c.authorId = :authorId")
    Optional<TaskComment> findByIdAndAuthorId(@Param("id") UUID id, @Param("authorId") UUID authorId);
    
    @Query("SELECT c FROM TaskComment c WHERE c.guuid = :guuid")
    Optional<TaskComment> findByGuuid(@Param("guuid") UUID guuid);
}
