package com.example.taskmanagement.dto;

import lombok.Data;
import lombok.Builder;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class TimesheetResponse {
    private String userId;
    private String userName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double totalHours;
    private Double billableHours;
    private List<TimesheetEntry> entries;
    private Map<String, Double> projectBreakdown;
    private Map<String, Double> taskBreakdown;
    
    @Data
    @Builder
    public static class TimesheetEntry {
        private String taskId;
        private String taskTitle;
        private String projectId;
        private String projectName;
        private LocalDate date;
        private Double hours;
        private String description;
        private Boolean billable;
        private Double hourlyRate;
        private String entryType; // TIMER or MANUAL
    }
}
