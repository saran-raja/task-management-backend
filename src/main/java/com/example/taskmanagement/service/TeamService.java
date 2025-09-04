package com.example.taskmanagement.service;

import com.example.taskmanagement.entity.Team;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface TeamService {
    CustomResponse<Team> createTeam(Team team);
    CustomResponse<Page<com.example.taskmanagement.response.TeamResponse>> listTeams(String filter, Pageable pageable);
    CustomResponse<Team> getTeam(UUID id);
    CustomResponse<Team> updateTeam(UUID id, Team team);
    CustomResponse<Void> deleteTeam(UUID id);
    CustomResponse<Team> addMember(UUID teamId, UUID userId);
    CustomResponse<Team> removeMember(UUID teamId, UUID userId);
    CustomResponse<List<UserResponse>> listMembers(UUID teamId);
}
