package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.entity.Team;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.exception.ResourceNotFoundException;
import com.example.taskmanagement.repository.TeamRepository;
import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.response.UserResponse;
import com.example.taskmanagement.service.TeamService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeamServiceImpl implements TeamService {
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;
    private final com.example.taskmanagement.mapper.TeamMapper teamMapper;

    @Override
    @Transactional
    public CustomResponse<Team> createTeam(Team team) {
        team.setCreatedAt(Instant.now());
        team.setUpdatedAt(Instant.now());
        if (team.getMembers() == null)
            team.setMembers(new java.util.HashSet<>());
            
        Team savedTeam = teamRepository.save(team);
        return CustomResponse.success(
            savedTeam,
            "Team created successfully",
            HttpStatus.CREATED
        );
    }

    @Override
    public CustomResponse<Page<com.example.taskmanagement.response.TeamResponse>> listTeams(String filter, Pageable pageable) {
        Page<Team> teams;
        if (filter != null && !filter.isEmpty()) {
            teams = teamRepository.findByNameContainingIgnoreCase(filter, pageable);
        } else {
            teams = teamRepository.findAll(pageable);
        }
        Page<com.example.taskmanagement.response.TeamResponse> teamResponses = teams.map(team -> teamMapper.toResponse(team));
        return CustomResponse.success(
            teamResponses,
            teamResponses.isEmpty() ? "No teams found" : "Teams retrieved successfully",
            HttpStatus.OK
        );
    }

    @Override
    public CustomResponse<Team> getTeam(UUID id) {
        Team team = teamRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Team not found with id: " + id));
        return CustomResponse.success(
            team,
            "Team retrieved successfully",
            HttpStatus.OK
        );
    }

    @Override
    @Transactional
    public CustomResponse<Team> updateTeam(UUID id, Team updated) {
        Team existing = teamRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Team not found with id: " + id));
            
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setUpdatedAt(Instant.now());
        
        Team savedTeam = teamRepository.save(existing);
        return CustomResponse.success(
            savedTeam,
            "Team updated successfully",
            HttpStatus.OK
        );
    }

    @Override
    @Transactional
    public CustomResponse<Void> deleteTeam(UUID id) {
        if (!teamRepository.existsById(id)) {
            throw new ResourceNotFoundException("Team not found with id: " + id);
        }
        teamRepository.deleteById(id);
        return CustomResponse.success(
            null,
            "Team deleted successfully",
            HttpStatus.NO_CONTENT
        );
    }

    @Override
    @Transactional
    public CustomResponse<Team> addMember(UUID teamId, UUID userId) {
        Team team = teamRepository.findById(teamId)
            .orElseThrow(() -> new ResourceNotFoundException("Team not found with id: " + teamId));
            
        // Verify user exists
        userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        if (team.getMembers() == null) {
            team.setMembers(new java.util.HashSet<>());
        }
        
        if (team.getMembers().contains(userId)) {
            throw new IllegalStateException("User is already a member of this team");
        }
        
        team.getMembers().add(userId);
        team.setUpdatedAt(Instant.now());
        
        Team updatedTeam = teamRepository.save(team);
        return CustomResponse.success(
            updatedTeam,
            "Member added to team successfully",
            HttpStatus.OK
        );
    }

    @Override
    @Transactional
    public CustomResponse<Team> removeMember(UUID teamId, UUID userId) {
        Team team = teamRepository.findById(teamId)
            .orElseThrow(() -> new ResourceNotFoundException("Team not found with id: " + teamId));
            
        if (team.getMembers() == null || !team.getMembers().contains(userId)) {
            throw new ResourceNotFoundException("User is not a member of this team");
        }
        
        team.getMembers().remove(userId);
        team.setUpdatedAt(Instant.now());
        
        Team updatedTeam = teamRepository.save(team);
        return CustomResponse.success(
            updatedTeam,
            "Member removed from team successfully",
            HttpStatus.OK
        );
    }

    @Override
    public CustomResponse<List<UserResponse>> listMembers(UUID teamId) {
        Team team = teamRepository.findById(teamId)
            .orElseThrow(() -> new ResourceNotFoundException("Team not found with id: " + teamId));
            
        Set<UUID> memberIds = team.getMembers() == null ? 
            Collections.emptySet() :
            new java.util.HashSet<>(team.getMembers());
        
        if (memberIds.isEmpty()) {
            return CustomResponse.success(
                Collections.emptyList(),
                "No members found in the team",
                HttpStatus.OK
            );
        }
        
        // Fetch full user details for all member IDs
        List<User> users = userRepository.findAllById(memberIds);
        
        // Convert to UserResponse DTOs
        List<UserResponse> memberDetails = users.stream()
            .map(user -> UserResponse.builder()
                .id(user.getGuuid().toString())
                .guuid(user.getGuuid().toString())
                .email(user.getEmail())
                .username(user.getUsername())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .avatarUrl(user.getAvatarUrl())
                .roles(user.getRoles() != null ? 
                    user.getRoles().stream()
                        .map(role -> role.getName())
                        .collect(Collectors.toSet()) : 
                    Collections.emptySet())
                .status(user.getStatus().toString())
                .lastLogin(user.getLastLogin())
                .createdDate(user.getCreatedDate())
                .lastModifiedDate(user.getModifiedDate())
                .build())
            .collect(Collectors.toList());
                
        return CustomResponse.success(
            memberDetails,
            "Team members retrieved successfully",
            HttpStatus.OK
        );
    }
}
