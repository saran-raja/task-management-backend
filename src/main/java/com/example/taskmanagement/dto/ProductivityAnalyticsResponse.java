package com.example.taskmanagement.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductivityAnalyticsResponse {
    
    // Overall metrics
    private Double totalHours;
    private Double averageHoursPerDay;
    private Integer totalSessions;
    private Double billableHours;
    private Double billableAmount;
    
    // Daily breakdown
    private List<DailyProductivity> dailyProductivity;
    
    // Project breakdown
    private List<ProjectTimeBreakdown> projectBreakdown;
    
    // Task breakdown
    private List<TaskTimeBreakdown> taskBreakdown;
    
    // Trends
    private ProductivityTrends trends;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyProductivity {
        private LocalDate date;
        private Double hours;
        private Integer sessions;
        private Double billableHours;
        private Double efficiency; // hours worked / hours available
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProjectTimeBreakdown {
        private String projectId;
        private String projectName;
        private Double hours;
        private Double percentage;
        private Double billableHours;
        private Integer taskCount;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TaskTimeBreakdown {
        private String taskId;
        private String taskTitle;
        private Double hours;
        private String status;
        private Boolean isCompleted;
        private Double estimatedHours;
        private Double variance; // actual vs estimated
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductivityTrends {
        private Double weekOverWeekChange; // percentage change
        private Double monthOverMonthChange;
        private String mostProductiveDay;
        private String mostProductiveTimeSlot;
        private Double averageSessionLength;
        private Integer totalBreaks;
    }
}
