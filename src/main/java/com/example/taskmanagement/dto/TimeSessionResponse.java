package com.example.taskmanagement.dto;

import com.example.taskmanagement.entity.TimeSession;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeSessionResponse {
    
    private UUID id;
    private UUID taskId;
    private UUID userId;
    private String userName;
    private String taskTitle;
    private String projectName;
    
    private Instant startTime;
    private Instant endTime;
    private Boolean isActive;
    private String description;
    
    private Long durationSeconds;
    private Double hours;
    
    private Boolean isBillable;
    private Double hourlyRate;
    private Double billableAmount;
    private UUID clientId;
    private String clientName;
    
    private TimeSession.SessionType sessionType;
    private TimeSession.SessionStatus status;
    
    private Instant createdAt;
    private Instant updatedAt;
}
