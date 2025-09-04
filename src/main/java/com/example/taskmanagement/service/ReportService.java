package com.example.taskmanagement.service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public interface ReportService {
    Map<String, Object> getProductivityMetrics(UUID userId, Instant startDate, Instant endDate);
    Map<String, Object> getProjectSummary(UUID projectId);
    Map<String, Object> getOverdueTasks(UUID userId);
    Map<String, Object> getTeamWorkload(UUID teamId);
    Map<String, Object> getTaskCompletionTrends(UUID userId, Instant startDate, Instant endDate, UUID teamId, UUID projectId, String granularity);
}
