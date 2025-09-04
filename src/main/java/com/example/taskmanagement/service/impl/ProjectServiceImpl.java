package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.entity.Project;
import com.example.taskmanagement.exception.ResourceNotFoundException;
import com.example.taskmanagement.repository.ProjectRepository;
import com.example.taskmanagement.repository.TeamRepository;
import com.example.taskmanagement.entity.Team;
import com.example.taskmanagement.dto.ProjectDetailsResponse;
import java.util.List;
import java.util.stream.Collectors;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor

public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final TeamRepository teamRepository;

    @Override
    @Transactional
    public CustomResponse<Project> createProject(Project project, String ownerId) {
        try {
            UUID ownerUuid = UUID.fromString(ownerId);
            project.setOwner(ownerUuid);
            
            // Only add selected team/user IDs; do not add owner automatically
            if (project.getTeam() == null) {
                project.setTeam(new java.util.HashSet<>());
            }
            // No ownerUuid added here
            Project savedProject = projectRepository.save(project);
            return CustomResponse.success(
                savedProject,
                "Project created successfully",
                HttpStatus.CREATED
            );
        } catch (IllegalArgumentException e) {
            return CustomResponse.error(
                "Invalid owner ID format: " + e.getMessage(),
                HttpStatus.BAD_REQUEST
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to create project: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @Override
    public CustomResponse<Page<Project>> listProjects(String filter, Pageable pageable) {
        try {
            Page<Project> projects;
            if (filter != null && !filter.isEmpty()) {
                projects = projectRepository.findByNameContainingIgnoreCase(filter, pageable);
            } else {
                projects = projectRepository.findAll(pageable);
            }
            return CustomResponse.success(
                projects,
                projects.isEmpty() ? "No projects found" : "Projects retrieved successfully",
                HttpStatus.OK
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to retrieve projects: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @Override
    public CustomResponse<Project> getProject(UUID id) {
        try {
            Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
            return CustomResponse.success(
                project,
                "Project retrieved successfully",
                HttpStatus.OK
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to retrieve project: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @Override
    public CustomResponse<ProjectDetailsResponse> getProjectWithTeams(UUID id) {
        try {
            Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

            List<Team> teams = project.getTeam() == null ? List.of() :
                project.getTeam().stream()
                    .map(teamId -> teamRepository.findById(teamId).orElse(null))
                    .filter(java.util.Objects::nonNull)
                    .collect(Collectors.toList());

            ProjectDetailsResponse response = new ProjectDetailsResponse(project, teams);
            return CustomResponse.success(
                response,
                "Project with teams retrieved successfully",
                HttpStatus.OK
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to retrieve project with teams: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @Override
    @Transactional
    public CustomResponse<Project> updateProject(UUID id, Project project) {
        try {
            Project existingProject = projectRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
            
            // Update fields
            if (project.getName() != null) existingProject.setName(project.getName());
            if (project.getDescription() != null) existingProject.setDescription(project.getDescription());
            if (project.getStatus() != null) existingProject.setStatus(project.getStatus());
            if (project.getStartDate() != null) existingProject.setStartDate(project.getStartDate());
            if (project.getEndDate() != null) existingProject.setEndDate(project.getEndDate());
            if (project.getTeam() != null) existingProject.setTeam(project.getTeam());
            // The @LastModifiedDate in BaseEntity will handle the update timestamp
            Project updatedProject = projectRepository.save(existingProject);
            return CustomResponse.success(
                updatedProject,
                "Project updated successfully",
                HttpStatus.OK
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to update project: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @Override
    @Transactional
    public CustomResponse<Void> deleteProject(UUID id) {
        try {
            Project project = projectRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
            
            projectRepository.delete(project);
            
            return CustomResponse.success(
                null,
                "Project deleted successfully",
                HttpStatus.NO_CONTENT
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to delete project: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @Override
    @Transactional
    public CustomResponse<Project> addMember(UUID projectId, UUID userId) {
        try {
            Project project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
            
            if (project.getTeam() == null || project.getTeam().contains(userId)) {
                return CustomResponse.error(
                    "User is already a member of this project",
                    HttpStatus.CONFLICT
                );
            }
            
            project.getTeam().add(userId);
            
            // The @LastModifiedDate in BaseEntity will handle the update timestamp
            Project updatedProject = projectRepository.save(project);
            return CustomResponse.success(
                updatedProject,
                "Member added to project successfully",
                HttpStatus.OK
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to add member to project: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @Override
    @Transactional
    public CustomResponse<Project> removeMember(UUID projectId, UUID userId) {
        try {
            Project project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
            
            if (project.getTeam() == null || !project.getTeam().contains(userId)) {
                return CustomResponse.error(
                    "User is not a member of this project",
                    HttpStatus.NOT_FOUND
                );
            }
            
            project.getTeam().remove(userId);
            
            // The @LastModifiedDate in BaseEntity will handle the update timestamp
            Project updatedProject = projectRepository.save(project);
            return CustomResponse.success(
                updatedProject,
                "Member removed from project successfully",
                HttpStatus.OK
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to remove member from project: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @Override
    public CustomResponse<Set<UUID>> listMembers(UUID projectId) {
        try {
            Project project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
            
            return CustomResponse.success(
                project.getTeam(),
                "Members retrieved successfully",
                HttpStatus.OK
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to retrieve members: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }
}
