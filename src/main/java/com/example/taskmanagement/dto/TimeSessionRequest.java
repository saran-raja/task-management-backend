package com.example.taskmanagement.dto;

import com.example.taskmanagement.entity.TimeSession;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeSessionRequest {
    
    @NotNull(message = "Task ID is required")
    private UUID taskId;

    private String description;

    private Instant startTime;
    private Instant endTime;

    private Boolean isBillable;
    private Double hourlyRate;
    private UUID clientId;

    private TimeSession.SessionType sessionType;
}
