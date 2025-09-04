package com.example.taskmanagement.dto;

import com.example.taskmanagement.entity.TimeEntry;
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
public class TimeEntryResponse {
    
    private UUID id;
    private UUID taskId;
    private UUID userId;
    private String userName;
    private Instant startTime;
    private Instant endTime;
    private Long durationMinutes;
    private String description;
    private TimeEntry.TimeEntryType type;
    private Boolean billable;
    private Double hourlyRate;
    private Boolean isRunning;
    private Instant createdAt;
    private Instant updatedAt;
    
    // Calculated fields
    private String formattedDuration;
    private Double totalCost;
}
