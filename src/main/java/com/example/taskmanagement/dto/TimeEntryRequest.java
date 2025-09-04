package com.example.taskmanagement.dto;

import com.example.taskmanagement.entity.TimeEntry;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeEntryRequest {
    
    @NotNull(message = "Task ID is required")
    private UUID taskId;
    
    private Instant startTime;
    
    private Instant endTime;
    
    @Positive(message = "Duration must be positive")
    private Long durationMinutes;
    
    private String description;
    
    private TimeEntry.TimeEntryType type;
    
    private Boolean billable;
    
    private Double hourlyRate;
}
