package com.example.taskmanagement.dto;

import lombok.Data;
import java.time.Instant;

@Data
public class ManualTimeEntryRequest {
    private Double hours;
    private String description;
    private Instant date;
    private Boolean billable;
    private Double hourlyRate;
}
