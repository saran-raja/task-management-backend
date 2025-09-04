package com.example.taskmanagement.controller;

import com.example.taskmanagement.entity.Team;
import com.example.taskmanagement.mapper.TeamMapper;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.response.TeamResponse;
import com.example.taskmanagement.response.UserResponse;
import com.example.taskmanagement.service.TeamService;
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

import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing teams.
 * Provides endpoints for creating, retrieving, updating, and deleting teams,
 * as well as managing team members.
 */
@Tag(name = "Teams", description = "Endpoints for team management")
@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {
    private final TeamService teamService;
    private final TeamMapper teamMapper;

    @Operation(
        summary = "Create a new team",
        description = "Creates a new team with the provided details.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully created team"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
        }
    )
    @PostMapping
    public ResponseEntity<CustomResponse<Team>> create(
            @Parameter(description = "Team details", required = true)
            @Valid @RequestBody Team team) {
        CustomResponse<Team> response = teamService.createTeam(team);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(
        summary = "List all teams",
        description = "Retrieves a paginated list of teams with optional filtering.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved teams")
        }
    )
    @GetMapping
    public ResponseEntity<CustomResponse<Page<TeamResponse>>> list(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(value = "page", defaultValue = "0") int page,
            
            @Parameter(description = "Number of items per page", example = "20")
            @RequestParam(value = "size", defaultValue = "20") int size,
            
            @Parameter(description = "Filter criteria (e.g., 'name:backend')", example = "name:backend")
            @RequestParam(value = "filter", required = false) String filter
    ) {
        Pageable pageable = PageRequest.of(page, size);
        CustomResponse<Page<TeamResponse>> response = teamService.listTeams(filter, pageable);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(
        summary = "Get team by ID",
        description = "Retrieves detailed information about a specific team.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved team"),
            @ApiResponse(responseCode = "404", description = "Team not found")
        }
    )
    @PreAuthorize("hasAuthority('TEAM_VIEW_DETAIL') or hasAuthority('ROLE_ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<CustomResponse<TeamResponse>> get(
            @Parameter(description = "Team ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id) {
        CustomResponse<Team> teamResponse = teamService.getTeam(id);
        if (teamResponse.isSuccess()) {
            TeamResponse mappedResponse = teamMapper.toResponse(teamResponse.getData());
            return ResponseEntity.status(teamResponse.getStatus())
                .body(CustomResponse.success(
                    mappedResponse,
                    teamResponse.getMessage(),
                    HttpStatus.OK
                ));
        }
        return ResponseEntity.status(teamResponse.getStatus())
            .body(CustomResponse.error(
                teamResponse.getMessage(),
                HttpStatus.NOT_FOUND
            ));
    }

    @Operation(
        summary = "Update team",
        description = "Updates an existing team with new information.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully updated team"),
            @ApiResponse(responseCode = "404", description = "Team not found")
        }
    )
    @PutMapping("/{id}")
    public ResponseEntity<CustomResponse<Team>> update(
            @Parameter(description = "Team ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id,
            
            @Parameter(description = "Updated team details", required = true)
            @Valid @RequestBody Team team) {
        CustomResponse<Team> response = teamService.updateTeam(id, team);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(
        summary = "Delete team",
        description = "Deletes a team by its ID. This operation cannot be undone.",
        responses = {
            @ApiResponse(responseCode = "204", description = "Successfully deleted team"),
            @ApiResponse(responseCode = "404", description = "Team not found")
        }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<CustomResponse<Void>> delete(
            @Parameter(description = "Team ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id) {
        CustomResponse<Void> response = teamService.deleteTeam(id);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(
        summary = "Add member to team",
        description = "Adds a user to the specified team.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully added member"),
            @ApiResponse(responseCode = "404", description = "Team or user not found")
        }
    )
    @PostMapping("/{id}/members/{userId}")
    public ResponseEntity<CustomResponse<Team>> addMember(
            @Parameter(description = "Team ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id,
            
            @Parameter(description = "User ID to add to the team", required = true, example = "223e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID userId) {
        CustomResponse<Team> response = teamService.addMember(id, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(
        summary = "Remove member from team",
        description = "Removes a user from the specified team.",
        responses = {
            @ApiResponse(responseCode = "204", description = "Successfully removed member"),
            @ApiResponse(responseCode = "404", description = "Team or user not found")
        }
    )
    @DeleteMapping("/{id}/members/{userId}")
    public ResponseEntity<CustomResponse<Team>> removeMember(
            @Parameter(description = "Team ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id,
            
            @Parameter(description = "User ID to remove from the team", required = true, example = "223e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID userId) {
        CustomResponse<Team> response = teamService.removeMember(id, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(
        summary = "List team members",
        description = "Retrieves a list of user IDs that are members of the specified team.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved team members"),
            @ApiResponse(responseCode = "404", description = "Team not found")
        }
    )
    @GetMapping("/{id}/members")
    public ResponseEntity<CustomResponse<List<UserResponse>>> listMembers(
            @Parameter(description = "Team ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id) {
        CustomResponse<List<UserResponse>> response = teamService.listMembers(id);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @Operation(
        summary = "Get team projects",
        description = "Retrieves all projects associated with the specified team.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved team projects"),
            @ApiResponse(responseCode = "404", description = "Team not found")
        }
    )
    @GetMapping("/{id}/projects")
    public ResponseEntity<CustomResponse<Object>> getTeamProjects(
            @Parameter(description = "Team ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id) {
        // For now, return empty list as placeholder
        return ResponseEntity.ok(CustomResponse.success(
            java.util.Collections.emptyList(),
            "Team projects retrieved successfully",
            org.springframework.http.HttpStatus.OK
        ));
    }

    @Operation(
        summary = "Get team activity",
        description = "Retrieves activity log for the specified team.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved team activity"),
            @ApiResponse(responseCode = "404", description = "Team not found")
        }
    )
    @GetMapping("/{id}/activity")
    public ResponseEntity<CustomResponse<Object>> getTeamActivity(
            @Parameter(description = "Team ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id) {
        // For now, return empty list as placeholder
        return ResponseEntity.ok(CustomResponse.success(
            java.util.Collections.emptyList(),
            "Team activity retrieved successfully",
            org.springframework.http.HttpStatus.OK
        ));
    }
}
