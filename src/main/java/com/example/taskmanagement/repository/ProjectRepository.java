package com.example.taskmanagement.repository;

import com.example.taskmanagement.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Project entities.
 * Provides CRUD operations and custom query methods for Project entities.
 */
public interface ProjectRepository extends JpaRepository<Project, UUID> {
    
    /**
     * Finds a project by its guuid.
     *
     * @param guuid the guuid to search for
     * @return an Optional containing the project if found
     */
    Optional<Project> findByGuuid(UUID guuid);
    
    /**
     * Checks if a project with the given name exists.
     *
     * @param name the name to check
     * @return true if a project with the given name exists, false otherwise
     */
    boolean existsByName(String name);
    
    /**
     * Finds projects whose name contains the given string (case-insensitive).
     *
     * @param name the string to search for in project names
     * @param pageable pagination information
     * @return a page of matching projects
     */
    Page<Project> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
