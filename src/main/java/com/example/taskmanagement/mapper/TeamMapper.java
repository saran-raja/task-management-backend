package com.example.taskmanagement.mapper;

import com.example.taskmanagement.entity.Team;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.request.TeamRequest;
import com.example.taskmanagement.response.TeamResponse;
import com.example.taskmanagement.response.TeamMemberResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Mapper for converting between Team entities and DTOs.
 */
@Component
@RequiredArgsConstructor
public class TeamMapper {
    private final UserRepository userRepository;

    /**
     * Converts a TeamRequest to a new Team entity.
     */
    public Team toEntity(TeamRequest request) {
        return Team.builder()
                .name(request.getName())
                .description(request.getDescription())
                .members(request.getMembers())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    /**
     * Converts a Team entity to a TeamResponse DTO.
     */
    public TeamResponse toResponse(Team team) {
        List<TeamMemberResponse> memberResponses = team.getMembers().stream()
                .map(this::convertUserToMemberResponse)
                .collect(Collectors.toList());

        return TeamResponse.builder()
                .id(team.getId())
                .name(team.getName())
                .description(team.getDescription())
                .members(memberResponses)
                .createdAt(team.getCreatedAt())
                .updatedAt(team.getUpdatedAt())
                .build();
    }

    /**
     * Converts a User UUID to a TeamMemberResponse.
     */
    private TeamMemberResponse convertUserToMemberResponse(UUID userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return TeamMemberResponse.builder()
                    .id(userId)
                    .firstName("Unknown")
                    .lastName("User")
                    .email("unknown@example.com")
                    .username("unknown")
                    .avatarUrl(null)
                    .build();
        }

        return TeamMemberResponse.builder()
                .id(user.getGuuid())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .username(user.getUsername())
                .avatarUrl(user.getAvatarUrl())
                .build();
    }

    /**
     * Updates a Team entity from a TeamRequest.
     */
    public void updateEntityFromRequest(TeamRequest request, Team team) {
        if (request.getName() != null) {
            team.setName(request.getName());
        }
        if (request.getDescription() != null) {
            team.setDescription(request.getDescription());
        }
        if (request.getMembers() != null) {
            team.setMembers(request.getMembers());
        }
        
        team.setUpdatedAt(Instant.now());
    }
}
