package com.example.taskmanagement.controller;

import com.example.taskmanagement.dto.TimeSessionRequest;
import com.example.taskmanagement.dto.TimeSessionResponse;
import com.example.taskmanagement.dto.ProductivityAnalyticsResponse;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.dto.ManualTimeEntryRequest;
import com.example.taskmanagement.dto.TimesheetResponse;
import com.example.taskmanagement.service.TimeTrackingService;
import com.example.taskmanagement.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/time-tracking")
@RequiredArgsConstructor
public class TimeTrackingController {

    private final TimeTrackingService timeTrackingService;

    private String extractUserIdFromAuthentication(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userPrincipal.getUserId();
    }

    // Timer operations
    @PostMapping("/start/{taskId}")
    public ResponseEntity<CustomResponse<TimeSessionResponse>> startTimer(
            @PathVariable UUID taskId,
            @RequestBody(required = false) TimeSessionRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        if (request == null) {
            request = TimeSessionRequest.builder().taskId(taskId).build();
        }

        CustomResponse<TimeSessionResponse> response = timeTrackingService.startTimer(taskId, userId, request);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping("/stop")
    public ResponseEntity<CustomResponse<TimeSessionResponse>> stopTimer() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<TimeSessionResponse> response = timeTrackingService.stopTimer(userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping("/pause")
    public ResponseEntity<CustomResponse<TimeSessionResponse>> pauseTimer() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<TimeSessionResponse> response = timeTrackingService.pauseTimer(userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping("/resume")
    public ResponseEntity<CustomResponse<TimeSessionResponse>> resumeTimer() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<TimeSessionResponse> response = timeTrackingService.resumeTimer(userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/current")
    public ResponseEntity<CustomResponse<TimeSessionResponse>> getCurrentSession() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<TimeSessionResponse> response = timeTrackingService.getCurrentSession(userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    // Session management
    @PostMapping("/sessions")
    public ResponseEntity<CustomResponse<TimeSessionResponse>> createTimeSession(
            @Valid @RequestBody TimeSessionRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<TimeSessionResponse> response = timeTrackingService.createTimeSession(request, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PutMapping("/sessions/{sessionId}")
    public ResponseEntity<CustomResponse<TimeSessionResponse>> updateTimeSession(
            @PathVariable UUID sessionId,
            @Valid @RequestBody TimeSessionRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<TimeSessionResponse> response = timeTrackingService.updateTimeSession(sessionId, request, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @DeleteMapping("/sessions/{sessionId}")
    public ResponseEntity<CustomResponse<Void>> deleteTimeSession(@PathVariable UUID sessionId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<Void> response = timeTrackingService.deleteTimeSession(sessionId, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<CustomResponse<TimeSessionResponse>> getTimeSession(@PathVariable UUID sessionId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<TimeSessionResponse> response = timeTrackingService.getTimeSession(sessionId, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping("/sessions/{sessionId}/stop")
    public ResponseEntity<CustomResponse<TimeSessionResponse>> stopSession(@PathVariable UUID sessionId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<TimeSessionResponse> response = timeTrackingService.stopSession(sessionId, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    // Task-level time tracking endpoints
    @PostMapping("/tasks/{taskId}/timer/start")
    public ResponseEntity<CustomResponse<TimeSessionResponse>> startTaskTimer(@PathVariable UUID taskId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<TimeSessionResponse> response = timeTrackingService.startTaskTimer(taskId, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping("/tasks/{taskId}/timer/stop")
    public ResponseEntity<CustomResponse<TimeSessionResponse>> stopTaskTimer(@PathVariable UUID taskId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<TimeSessionResponse> response = timeTrackingService.stopTaskTimer(taskId, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping("/tasks/{taskId}/timer/pause")
    public ResponseEntity<CustomResponse<TimeSessionResponse>> pauseTaskTimer(@PathVariable UUID taskId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<TimeSessionResponse> response = timeTrackingService.pauseTaskTimer(taskId, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping("/tasks/{taskId}/timer/resume")
    public ResponseEntity<CustomResponse<TimeSessionResponse>> resumeTaskTimer(@PathVariable UUID taskId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<TimeSessionResponse> response = timeTrackingService.resumeTaskTimer(taskId, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/tasks/{taskId}/timer/current")
    public ResponseEntity<CustomResponse<TimeSessionResponse>> getCurrentTaskTimer(@PathVariable UUID taskId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<TimeSessionResponse> response = timeTrackingService.getCurrentTaskTimer(taskId, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/tasks/{taskId}/total-time")
    public ResponseEntity<CustomResponse<Map<String, Object>>> getTaskTotalTime(@PathVariable UUID taskId) {
        CustomResponse<Map<String, Object>> response = timeTrackingService.getTaskTotalTime(taskId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    // Manual time entry endpoints
    @PostMapping("/tasks/{taskId}/manual-entry")
    public ResponseEntity<CustomResponse<TimeSessionResponse>> addManualTimeEntry(
            @PathVariable UUID taskId,
            @RequestBody ManualTimeEntryRequest request,
            Authentication authentication) {
        String userId = extractUserIdFromAuthentication(authentication);
        CustomResponse<TimeSessionResponse> response = timeTrackingService.addManualTimeEntry(taskId, request, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    // Timesheet endpoints
    @GetMapping("/timesheets/daily")
    public ResponseEntity<CustomResponse<TimesheetResponse>> getDailyTimesheet(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<TimesheetResponse> response = timeTrackingService.getDailyTimesheet(userId, date);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/timesheets/weekly")
    public ResponseEntity<CustomResponse<TimesheetResponse>> getWeeklyTimesheet(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<TimesheetResponse> response = timeTrackingService.getWeeklyTimesheet(userId, startDate);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/timesheets/user/{userId}/daily")
    public ResponseEntity<CustomResponse<TimesheetResponse>> getUserDailyTimesheet(
            @PathVariable String userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        CustomResponse<TimesheetResponse> response = timeTrackingService.getDailyTimesheet(userId, date);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/timesheets/user/{userId}/weekly")
    public ResponseEntity<CustomResponse<TimesheetResponse>> getUserWeeklyTimesheet(
            @PathVariable String userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate) {
        CustomResponse<TimesheetResponse> response = timeTrackingService.getWeeklyTimesheet(userId, startDate);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    // Session queries
    @GetMapping("/sessions")
    public ResponseEntity<CustomResponse<Page<TimeSessionResponse>>> getUserTimeSessions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        Pageable pageable = PageRequest.of(page, size);
        CustomResponse<Page<TimeSessionResponse>> response = timeTrackingService.getUserTimeSessions(userId, pageable);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/tasks/{taskId}/sessions")
    public ResponseEntity<CustomResponse<List<TimeSessionResponse>>> getTaskTimeSessions(@PathVariable UUID taskId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<List<TimeSessionResponse>> response = timeTrackingService.getTaskTimeSessions(taskId, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/projects/{projectId}/sessions")
    public ResponseEntity<CustomResponse<List<TimeSessionResponse>>> getProjectTimeSessions(@PathVariable UUID projectId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<List<TimeSessionResponse>> response = timeTrackingService.getProjectTimeSessions(projectId, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    // Analytics
    @GetMapping("/analytics/productivity")
    public ResponseEntity<CustomResponse<ProductivityAnalyticsResponse>> getProductivityAnalytics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String userId = userPrincipal.getUserId();

        CustomResponse<ProductivityAnalyticsResponse> response = 
            timeTrackingService.getProductivityAnalytics(userId, startDate, endDate);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/analytics/team/{projectId}")
    public ResponseEntity<CustomResponse<ProductivityAnalyticsResponse>> getTeamProductivityAnalytics(
            @PathVariable UUID projectId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate) {
        CustomResponse<ProductivityAnalyticsResponse> response = 
            timeTrackingService.getTeamProductivityAnalytics(projectId, startDate, endDate);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/billable/{clientId}")
    public ResponseEntity<CustomResponse<List<TimeSessionResponse>>> getBillableHours(
            @PathVariable UUID clientId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate) {

        CustomResponse<List<TimeSessionResponse>> response = 
            timeTrackingService.getBillableHours(clientId, startDate, endDate);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    // Utility endpoints

    @GetMapping("/projects/{projectId}/total-time")
    public ResponseEntity<CustomResponse<Double>> getTotalTimeByProject(@PathVariable UUID projectId) {
        CustomResponse<Double> response = timeTrackingService.getTotalTimeByProject(projectId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    // Project time tracking endpoints for frontend integration
    @GetMapping("/projects/{projectId}/time-stats")
    public ResponseEntity<CustomResponse<Object>> getProjectTimeStats(@PathVariable String projectId) {
        // This will be implemented in the service layer
        Object timeStats = timeTrackingService.getProjectTimeStats(projectId);
        
        return ResponseEntity.ok(CustomResponse.success(timeStats, HttpStatus.OK));
    }

    @GetMapping("/projects/{projectId}/time-entries")
    public ResponseEntity<CustomResponse<Page<Object>>> getProjectTimeEntries(
            @PathVariable String projectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {
        
        // This will be implemented in the service layer
        Page<Object> timeEntries = timeTrackingService.getProjectTimeEntries(projectId, page, size);
        
        return ResponseEntity.ok(CustomResponse.success(timeEntries, HttpStatus.OK));
    }

    @GetMapping("/teams/{teamId}/time-stats")
    public ResponseEntity<CustomResponse<Object>> getTeamTimeStats(@PathVariable String teamId) {
        // This will be implemented in the service layer
        Object timeStats = timeTrackingService.getTeamTimeStats(teamId);
        
        return ResponseEntity.ok(CustomResponse.success(timeStats, HttpStatus.OK));
    }

    @GetMapping("/teams/{teamId}/time-entries")
    public ResponseEntity<CustomResponse<Page<Object>>> getTeamTimeEntries(
            @PathVariable String teamId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {
        
        // This will be implemented in the service layer
        Page<Object> timeEntries = timeTrackingService.getTeamTimeEntries(teamId, page, size);
        
        return ResponseEntity.ok(CustomResponse.success(timeEntries, HttpStatus.OK));
    }

    @GetMapping("/teams/{teamId}/timesheets")
    public ResponseEntity<CustomResponse<Object>> getTeamMemberTimesheets(
            @PathVariable String teamId,
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam String period) {
        
        // This will be implemented in the service layer
        Object timesheets = timeTrackingService.getTeamMemberTimesheets(teamId, startDate, endDate, period);
        
        return ResponseEntity.ok(CustomResponse.success(timesheets, HttpStatus.OK));
    }
}
