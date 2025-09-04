package com.example.taskmanagement.repository;

import com.example.taskmanagement.entity.CustomFieldDefinition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomFieldDefinitionRepository extends JpaRepository<CustomFieldDefinition, UUID> {
    
    List<CustomFieldDefinition> findByActiveTrueOrderByDisplayOrderAsc();
    
    List<CustomFieldDefinition> findByScopeAndActiveTrueOrderByDisplayOrderAsc(CustomFieldDefinition.FieldScope scope);
    
    List<CustomFieldDefinition> findByProjectIdAndActiveTrueOrderByDisplayOrderAsc(UUID projectId);
    
    List<CustomFieldDefinition> findByCreatedByAndActiveTrueOrderByDisplayOrderAsc(UUID createdBy);
    
    Optional<CustomFieldDefinition> findByFieldKeyAndActiveTrue(String fieldKey);
    
    @Query("SELECT cf FROM CustomFieldDefinition cf WHERE cf.active = true AND " +
           "(cf.scope = 'GLOBAL' OR " +
           "(cf.scope = 'PROJECT' AND cf.projectId = :projectId) OR " +
           "(cf.scope = 'USER' AND cf.createdBy = :userId)) " +
           "ORDER BY cf.displayOrder ASC")
    List<CustomFieldDefinition> findAvailableFieldsForTask(@Param("projectId") UUID projectId, @Param("userId") UUID userId);
    
    @Query("SELECT cf FROM CustomFieldDefinition cf WHERE cf.active = true AND " +
           "(cf.scope = 'GLOBAL' OR cf.createdBy = :userId) " +
           "ORDER BY cf.displayOrder ASC")
    List<CustomFieldDefinition> findAvailableFieldsForUser(@Param("userId") UUID userId);
    
    Page<CustomFieldDefinition> findByActiveTrue(Pageable pageable);
    
    boolean existsByFieldKeyAndActiveTrue(String fieldKey);
    
    @Query("SELECT COUNT(cf) FROM CustomFieldDefinition cf WHERE cf.createdBy = :userId AND cf.active = true")
    Long countByCreatedByAndActiveTrue(@Param("userId") UUID userId);
}
