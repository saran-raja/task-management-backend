package com.example.taskmanagement.service;

import com.example.taskmanagement.entity.Project;
import com.example.taskmanagement.response.CustomResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Set;
import java.util.UUID;

import com.example.taskmanagement.dto.ProjectDetailsResponse;

public interface ProjectService {
    CustomResponse<Project> createProject(Project project, String ownerId);
    CustomResponse<Page<Project>> listProjects(String filter, Pageable pageable);
    CustomResponse<Project> getProject(UUID id);
    CustomResponse<ProjectDetailsResponse> getProjectWithTeams(UUID id);
    CustomResponse<Project> updateProject(UUID id, Project project);
    CustomResponse<Void> deleteProject(UUID id);
    CustomResponse<Project> addMember(UUID projectId, UUID userId);
    CustomResponse<Project> removeMember(UUID projectId, UUID userId);
    CustomResponse<Set<UUID>> listMembers(UUID projectId);
}
