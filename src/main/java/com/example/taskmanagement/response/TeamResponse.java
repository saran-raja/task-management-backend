package com.example.taskmanagement.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class TeamResponse {
    private UUID id;
    private String name;
    private String description;
    private List<TeamMemberResponse> members;
    private Instant createdAt;
    private Instant updatedAt;
}
