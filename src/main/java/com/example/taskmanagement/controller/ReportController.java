package com.example.taskmanagement.controller;

import com.example.taskmanagement.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @GetMapping("/productivity")
    public ResponseEntity<Map<String, Object>> productivity(
            @RequestParam(value = "startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(value = "endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @RequestParam(value = "teamId", required = false) UUID teamId,
            @RequestParam(value = "userId", required = false) UUID userId,
            @RequestParam(value = "granularity", required = false) String granularity
    ) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String currentUserId;
        if (principal instanceof com.example.taskmanagement.security.UserPrincipal) {
            currentUserId = ((com.example.taskmanagement.security.UserPrincipal) principal).getUserId();
        } else if (principal instanceof String) {
            currentUserId = (String) principal;
        } else {
            throw new RuntimeException("Unknown principal type: " + principal.getClass());
        }
        
        // Use provided userId parameter or fall back to current user
        UUID targetUserId = userId != null ? userId : UUID.fromString(currentUserId);
        return ResponseEntity.ok(reportService.getProductivityMetrics(targetUserId, startDate, endDate));
    }

    @GetMapping("/project-summary/{projectId}")
    public ResponseEntity<Map<String, Object>> projectSummary(@PathVariable UUID projectId) {
        return ResponseEntity.ok(reportService.getProjectSummary(projectId));
    }

    @GetMapping("/overdue-tasks")
    public ResponseEntity<Map<String, Object>> overdueTasks() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String userId;
        if (principal instanceof com.example.taskmanagement.security.UserPrincipal) {
            userId = ((com.example.taskmanagement.security.UserPrincipal) principal).getUserId();
        } else if (principal instanceof String) {
            userId = (String) principal;
        } else {
            throw new RuntimeException("Unknown principal type: " + principal.getClass());
        }
        return ResponseEntity.ok(reportService.getOverdueTasks(UUID.fromString(userId)));
    }

    @GetMapping("/team-workload/{teamId}")
    public ResponseEntity<Map<String, Object>> teamWorkload(@PathVariable UUID teamId) {
        return ResponseEntity.ok(reportService.getTeamWorkload(teamId));
    }

    @GetMapping("/task-completion-trends")
    public ResponseEntity<Map<String, Object>> taskCompletionTrends(
            @RequestParam(value = "startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(value = "endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @RequestParam(value = "teamId", required = false) UUID teamId,
            @RequestParam(value = "projectId", required = false) UUID projectId,
            @RequestParam(value = "granularity", required = false) String granularity
    ) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String currentUserId;
        if (principal instanceof com.example.taskmanagement.security.UserPrincipal) {
            currentUserId = ((com.example.taskmanagement.security.UserPrincipal) principal).getUserId();
        } else if (principal instanceof String) {
            currentUserId = (String) principal;
        } else {
            throw new RuntimeException("Unknown principal type: " + principal.getClass());
        }
        
        return ResponseEntity.ok(reportService.getTaskCompletionTrends(
            UUID.fromString(currentUserId), startDate, endDate, teamId, projectId, granularity));
    }
}
