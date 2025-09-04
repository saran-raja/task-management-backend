package com.example.taskmanagement.service;

import com.example.taskmanagement.dto.TimeSessionRequest;
import com.example.taskmanagement.dto.TimeSessionResponse;
import com.example.taskmanagement.dto.ProductivityAnalyticsResponse;
import com.example.taskmanagement.dto.ManualTimeEntryRequest;
import com.example.taskmanagement.dto.TimesheetResponse;
import com.example.taskmanagement.response.CustomResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface TimeTrackingService {
    
    // Timer operations
    CustomResponse<TimeSessionResponse> startTimer(UUID taskId, String userId, TimeSessionRequest request);
    CustomResponse<TimeSessionResponse> stopTimer(String userId);
    CustomResponse<TimeSessionResponse> pauseTimer(String userId);
    CustomResponse<TimeSessionResponse> resumeTimer(String userId);
    CustomResponse<TimeSessionResponse> getCurrentSession(String userId);
    
    // Session management
    CustomResponse<TimeSessionResponse> createTimeSession(TimeSessionRequest request, String userId);
    CustomResponse<TimeSessionResponse> updateTimeSession(UUID sessionId, TimeSessionRequest request, String userId);
    CustomResponse<Void> deleteTimeSession(UUID sessionId, String userId);
    CustomResponse<TimeSessionResponse> getTimeSession(UUID sessionId, String userId);
    
    // Session queries
    CustomResponse<Page<TimeSessionResponse>> getUserTimeSessions(String userId, Pageable pageable);
    CustomResponse<List<TimeSessionResponse>> getTaskTimeSessions(UUID taskId, String userId);
    CustomResponse<List<TimeSessionResponse>> getProjectTimeSessions(UUID projectId, String userId);
    CustomResponse<List<TimeSessionResponse>> getTimeSessionsByDateRange(String userId, Instant startDate, Instant endDate);
    
    // Analytics
    CustomResponse<ProductivityAnalyticsResponse> getProductivityAnalytics(String userId, Instant startDate, Instant endDate);
    CustomResponse<ProductivityAnalyticsResponse> getTeamProductivityAnalytics(UUID projectId, Instant startDate, Instant endDate);
    CustomResponse<List<TimeSessionResponse>> getBillableHours(UUID clientId, Instant startDate, Instant endDate);
    
    // Utility methods
    CustomResponse<Double> getTotalTimeByTask(UUID taskId);
    CustomResponse<Double> getTotalTimeByProject(UUID projectId);
    CustomResponse<Double> getTotalTimeByUser(String userId, Instant startDate, Instant endDate);
    
    // Task-level timer operations
    CustomResponse<TimeSessionResponse> startTaskTimer(UUID taskId, String userId);
    CustomResponse<TimeSessionResponse> stopTaskTimer(UUID taskId, String userId);
    CustomResponse<TimeSessionResponse> pauseTaskTimer(UUID taskId, String userId);
    CustomResponse<TimeSessionResponse> resumeTaskTimer(UUID taskId, String userId);
    CustomResponse<TimeSessionResponse> getCurrentTaskTimer(UUID taskId, String userId);
    CustomResponse<Map<String, Object>> getTaskTotalTime(UUID taskId);
    
    // Manual time entry
    CustomResponse<TimeSessionResponse> addManualTimeEntry(UUID taskId, ManualTimeEntryRequest request, String userId);
    
    // Timesheet operations
    CustomResponse<TimesheetResponse> getDailyTimesheet(String userId, LocalDate date);
    CustomResponse<TimesheetResponse> getWeeklyTimesheet(String userId, LocalDate date);
    
    // Session management (additional method)
    CustomResponse<TimeSessionResponse> stopSession(UUID sessionId, String userId);
    
    // Maintenance
    void stopStaleActiveSessions();
    
    // Project and team time tracking methods for frontend integration
    Object getProjectTimeStats(String projectId);
    Page<Object> getProjectTimeEntries(String projectId, int page, int size);
    Object getTeamTimeStats(String teamId);
    Page<Object> getTeamTimeEntries(String teamId, int page, int size);
    Object getTeamMemberTimesheets(String teamId, String startDate, String endDate, String period);
}
