package com.example.taskmanagement.controller;

import com.example.taskmanagement.entity.Project;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.security.UserPrincipal;
import org.springframework.web.server.ResponseStatusException;
import com.example.taskmanagement.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Set;
import java.util.UUID;

/**
 * REST controller for managing projects.
 * Provides endpoints for creating, retrieving, updating, and deleting projects,
 * as well as managing project members.
 */
@Tag(name = "Projects", description = "Endpoints for project management")
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {
    private final ProjectService projectService;
    private final UserRepository userRepository;

    @Operation(
        summary = "Create a new project",
        description = "Creates a new project with the provided details. The authenticated user is set as the project owner.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully created project"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
        }
    )
    @PostMapping
    public ResponseEntity<CustomResponse<Project>> create(
            @Parameter(description = "Project details", required = true)
            @Valid @RequestBody Project project
    ) {
        try {
            // Get the authentication object from the security context
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            
            // Check if the principal is a UserPrincipal
            if (!(principal instanceof UserPrincipal)) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(CustomResponse.error("Invalid authentication context", HttpStatus.INTERNAL_SERVER_ERROR));
            }
            
            // Cast to UserPrincipal and get the user ID
            UserPrincipal userPrincipal = (UserPrincipal) principal;
            String userId = userPrincipal.getUserId();
            
            // Get the user from the repository using findById
            User user = userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found with ID: " + userId));
                    
            // Create the project
            CustomResponse<Project> response = projectService.createProject(project, user.getGuuid().toString());
            return ResponseEntity.status(response.getStatus()).body(response);
            
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode())
                .body(CustomResponse.error(e.getReason(), HttpStatus.valueOf(e.getStatusCode().value())));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error("Failed to create project: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    @Operation(
        summary = "List all projects",
        description = "Retrieves a paginated list of projects with optional filtering.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved projects")
        }
    )
    @GetMapping
    public ResponseEntity<CustomResponse<Page<Project>>> list(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(value = "page", defaultValue = "0") int page,
            
            @Parameter(description = "Number of items per page", example = "20")
            @RequestParam(value = "size", defaultValue = "20") int size,
            
            @Parameter(description = "Filter criteria (e.g., 'status:ACTIVE')", example = "status:ACTIVE")
            @RequestParam(value = "filter", required = false) String filter
    ) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            CustomResponse<Page<Project>> response = projectService.listProjects(filter, pageable);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error("Failed to retrieve projects: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    @Operation(
        summary = "Get project by ID",
        description = "Retrieves detailed information about a specific project.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved project"),
            @ApiResponse(responseCode = "404", description = "Project not found")
        }
    )
    @PreAuthorize("hasAuthority('PROJECT_VIEW_DETAIL') or hasAuthority('ROLE_ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<CustomResponse<Project>> get(
            @Parameter(description = "Project ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id) {
        try {
            CustomResponse<Project> response = projectService.getProject(id);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error("Failed to retrieve project: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    @Operation(
        summary = "Get project with full team details",
        description = "Retrieves detailed information about a specific project, including full team objects.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved project with teams"),
            @ApiResponse(responseCode = "404", description = "Project not found")
        }
    )
    @PreAuthorize("hasAuthority('PROJECT_VIEW_DETAIL') or hasAuthority('ROLE_ADMIN')")
    @GetMapping("/{id}/with-teams")
    public ResponseEntity<CustomResponse<com.example.taskmanagement.dto.ProjectDetailsResponse>> getWithTeams(
            @Parameter(description = "Project ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id) {
        try {
            CustomResponse<com.example.taskmanagement.dto.ProjectDetailsResponse> response = projectService.getProjectWithTeams(id);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error("Failed to retrieve project with teams: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    @Operation(
        summary = "Update project",
        description = "Updates an existing project with new information. Only project owners can update projects.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully updated project"),
            @ApiResponse(responseCode = "403", description = "Not authorized to update this project"),
            @ApiResponse(responseCode = "404", description = "Project not found")
        }
    )
    @PutMapping("/{id}")
    public ResponseEntity<CustomResponse<Project>> update(
            @Parameter(description = "Project ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id,
            
            @Parameter(description = "Updated project details", required = true)
            @Valid @RequestBody Project project) {
        try {
            CustomResponse<Project> response = projectService.updateProject(id, project);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error("Failed to update project: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CustomResponse<Void>> delete(@PathVariable UUID id) {
        try {
            CustomResponse<Void> response = projectService.deleteProject(id);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error("Failed to delete project: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    @PostMapping("/{id}/members/{userId}")
    public ResponseEntity<CustomResponse<Project>> addMember(
            @Parameter(description = "Project ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id,
            
            @Parameter(description = "User ID to add as member", required = true, example = "223e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID userId) {
        try {
            CustomResponse<Project> response = projectService.addMember(id, userId);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error("Failed to add member: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    @DeleteMapping("/{id}/members/{userId}")
    public ResponseEntity<CustomResponse<Project>> removeMember(
            @Parameter(description = "Project ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id,
            
            @Parameter(description = "User ID to remove from members", required = true, example = "223e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID userId) {
        try {
            CustomResponse<Project> response = projectService.removeMember(id, userId);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error("Failed to remove member: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    @GetMapping("/{id}/members")
    public ResponseEntity<CustomResponse<Set<UUID>>> listMembers(
            @Parameter(description = "Project ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id) {
        try {
            CustomResponse<Set<UUID>> response = projectService.listMembers(id);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error("Failed to list members: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }
}
