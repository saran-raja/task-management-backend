package com.example.taskmanagement.mapper;

import com.example.taskmanagement.entity.Project;
import com.example.taskmanagement.request.ProjectRequest;
import com.example.taskmanagement.response.ProjectResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Mapper for converting between Project entities and DTOs.
 */
@Component
public class ProjectMapper {

    /**
     * Converts a ProjectRequest to a new Project entity.
     * Sets the current authenticated user as the owner.
     * 
     * @param request The project request to convert
     * @return A new Project entity
     */
    public Project toEntity(ProjectRequest request) {
        if (request == null) {
            return null;
        }
        
        // Get the current user ID from the security context
        String currentUserId = SecurityContextHolder.getContext().getAuthentication().getName();
        
        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setStatus(request.getStatus() != null ? request.getStatus() : com.example.taskmanagement.entity.enums.ProjectStatus.PLANNED);
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());
        project.setOwner(UUID.fromString(currentUserId));
        project.setTeam(request.getTeamMembers());
        
        return project;
    }

    /**
     * Updates an existing Project entity from a ProjectRequest.
     * The owner is preserved from the existing project.
     *
     * @param request The project request containing updated data
     * @param existingProject The existing project to update
     * @return The updated project (same instance as existingProject)
     */
    public Project toEntity(ProjectRequest request, Project existingProject) {
        if (request == null || existingProject == null) {
            return existingProject;
        }

        existingProject.setName(request.getName());
        existingProject.setDescription(request.getDescription());
        existingProject.setStatus(request.getStatus() != null ? 
                request.getStatus() : 
                com.example.taskmanagement.entity.enums.ProjectStatus.PLANNED);
        existingProject.setStartDate(request.getStartDate());
        existingProject.setEndDate(request.getEndDate());
        existingProject.setTeam(request.getTeamMembers());
        
        return existingProject;
    }

    /**
     * Converts a Project entity to a ProjectResponse DTO.
     * 
     * @param project The project entity to convert
     * @return ProjectResponse DTO
     */
    public ProjectResponse toResponse(Project project) {
        if (project == null) {
            return null;
        }
        
        return ProjectResponse.builder()
                .id(project.getGuuid())
                .name(project.getName())
                .description(project.getDescription())
                .status(project.getStatus())
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .owner(project.getOwner())
                .teamMembers(project.getTeam())
                .createdAt(project.getCreatedDate())
                .updatedAt(project.getModifiedDate())
                .build();
    }

    /**
     * Updates a Project entity from a ProjectRequest.
     * 
     * @param request The project request containing updates
     * @param project The project entity to update
     */
    public void updateEntityFromRequest(ProjectRequest request, Project project) {
        if (request == null || project == null) {
            return;
        }
        
        if (request.getName() != null) {
            project.setName(request.getName());
        }
        
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }
        
        if (request.getStatus() != null) {
            project.setStatus(request.getStatus());
        }
        
        if (request.getStartDate() != null) {
            project.setStartDate(request.getStartDate());
        }
        
        if (request.getEndDate() != null) {
            project.setEndDate(request.getEndDate());
        }
        
        if (request.getTeamMembers() != null) {
            project.setTeam(request.getTeamMembers());
        }
        // No need to manually set updatedAt as it's handled by @LastModifiedDate in BaseEntity
    }
}
