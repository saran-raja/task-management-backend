package com.example.taskmanagement.repository;

import com.example.taskmanagement.entity.TaskCustomFieldValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TaskCustomFieldValueRepository extends JpaRepository<TaskCustomFieldValue, UUID> {
    
    List<TaskCustomFieldValue> findByTaskId(UUID taskId);
    
    Optional<TaskCustomFieldValue> findByTaskIdAndFieldDefinitionId(UUID taskId, UUID fieldDefinitionId);
    
    List<TaskCustomFieldValue> findByFieldDefinitionId(UUID fieldDefinitionId);
    
    @Query("SELECT tcfv FROM TaskCustomFieldValue tcfv JOIN tcfv.fieldDefinition fd WHERE tcfv.taskId = :taskId AND fd.active = true")
    List<TaskCustomFieldValue> findActiveFieldValuesByTaskId(@Param("taskId") UUID taskId);
    
    void deleteByTaskId(UUID taskId);
    
    void deleteByFieldDefinitionId(UUID fieldDefinitionId);
    
    @Query("SELECT COUNT(tcfv) FROM TaskCustomFieldValue tcfv WHERE tcfv.fieldDefinition.id = :fieldDefinitionId")
    Long countUsageByFieldDefinition(@Param("fieldDefinitionId") UUID fieldDefinitionId);
}
