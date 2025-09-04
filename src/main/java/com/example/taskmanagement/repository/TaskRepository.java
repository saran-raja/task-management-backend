package com.example.taskmanagement.repository;

import com.example.taskmanagement.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TaskRepository extends JpaRepository<Task, UUID> {
    // Filter by status
    org.springframework.data.domain.Page<Task> findByStatus(Task.Status status, org.springframework.data.domain.Pageable pageable);

    // Filter by priority
    org.springframework.data.domain.Page<Task> findByPriority(Task.Priority priority, org.springframework.data.domain.Pageable pageable);

    // Filter by assignee
    org.springframework.data.domain.Page<Task> findByAssignedTo(UUID assignedTo, org.springframework.data.domain.Pageable pageable);

    // Filter by project
    org.springframework.data.domain.Page<Task> findByProjectId(UUID projectId, org.springframework.data.domain.Pageable pageable);

    // Filter by tags (assuming tags is a Set<String> or similar)
    org.springframework.data.domain.Page<Task> findByTagsContaining(String tag, org.springframework.data.domain.Pageable pageable);

    // Full-text search on title and description (simple LIKE for now)
    @org.springframework.data.jpa.repository.Query("SELECT t FROM Task t WHERE LOWER(t.title) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(t.description) LIKE LOWER(CONCAT('%', :q, '%'))")
    org.springframework.data.domain.Page<Task> searchByText(@org.springframework.data.repository.query.Param("q") String query, org.springframework.data.domain.Pageable pageable);
    
    // Find template tasks
    org.springframework.data.domain.Page<Task> findByIsTemplateTrue(org.springframework.data.domain.Pageable pageable);
}
