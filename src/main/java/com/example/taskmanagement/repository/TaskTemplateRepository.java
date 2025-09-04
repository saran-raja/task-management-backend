package com.example.taskmanagement.repository;

import com.example.taskmanagement.entity.TaskTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TaskTemplateRepository extends JpaRepository<TaskTemplate, UUID> {
    
    List<TaskTemplate> findByCreatedByOrderByCreatedAtDesc(UUID createdBy);
    
    Page<TaskTemplate> findByCreatedBy(UUID createdBy, Pageable pageable);
    
    List<TaskTemplate> findByIsPublicTrueAndIsActiveTrueOrderByUsageCountDesc();
    
    Page<TaskTemplate> findByIsPublicTrueAndIsActiveTrue(Pageable pageable);
    
    List<TaskTemplate> findByCategoryAndIsActiveTrueOrderByUsageCountDesc(TaskTemplate.TemplateCategory category);
    
    Page<TaskTemplate> findByCategory(TaskTemplate.TemplateCategory category, Pageable pageable);
    
    List<TaskTemplate> findByProjectIdAndIsActiveTrueOrderByCreatedAtDesc(UUID projectId);
    
    @Query("SELECT t FROM TaskTemplate t WHERE t.isActive = true AND (t.isPublic = true OR t.createdBy = :userId) ORDER BY t.usageCount DESC")
    List<TaskTemplate> findAvailableTemplatesForUser(@Param("userId") UUID userId);
    
    @Query("SELECT t FROM TaskTemplate t WHERE t.isActive = true AND (t.isPublic = true OR t.createdBy = :userId) AND " +
           "(LOWER(t.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<TaskTemplate> searchTemplatesForUser(@Param("userId") UUID userId, @Param("searchTerm") String searchTerm, Pageable pageable);
    
    @Query("SELECT t FROM TaskTemplate t WHERE t.parentTemplate IS NULL AND t.isActive = true AND (t.isPublic = true OR t.createdBy = :userId)")
    List<TaskTemplate> findRootTemplatesForUser(@Param("userId") UUID userId);
    
    List<TaskTemplate> findByParentTemplateIdOrderByCreatedAtAsc(UUID parentTemplateId);
    
    @Query("SELECT COUNT(t) FROM TaskTemplate t WHERE t.createdBy = :userId")
    Long countByCreatedBy(@Param("userId") UUID userId);
    
    @Query("SELECT t FROM TaskTemplate t WHERE t.isActive = true ORDER BY t.usageCount DESC")
    List<TaskTemplate> findMostUsedTemplates(Pageable pageable);
}
