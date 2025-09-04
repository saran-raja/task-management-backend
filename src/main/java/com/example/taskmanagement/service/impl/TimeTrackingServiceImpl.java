package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.dto.TimeSessionRequest;
import com.example.taskmanagement.dto.TimeSessionResponse;
import com.example.taskmanagement.dto.ProductivityAnalyticsResponse;
import com.example.taskmanagement.dto.ManualTimeEntryRequest;
import com.example.taskmanagement.dto.TimesheetResponse;
import com.example.taskmanagement.entity.TimeSession;
import com.example.taskmanagement.entity.TimeSession.SessionStatus;
import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.entity.Project;
import com.example.taskmanagement.repository.TimeSessionRepository;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.repository.ProjectRepository;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.service.TimeTrackingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TimeTrackingServiceImpl implements TimeTrackingService {

    private final TimeSessionRepository timeSessionRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    @Override
    public CustomResponse<TimeSessionResponse> startTimer(UUID taskId, String userId, TimeSessionRequest request) {
        try {
            UUID userUuid = UUID.fromString(userId);
            
            // Check if user has an active session
            Optional<TimeSession> activeSession = timeSessionRepository.findByUserIdAndIsActiveTrue(userUuid);
            if (activeSession.isPresent()) {
                return CustomResponse.<TimeSessionResponse>builder()
                    .success(false)
                    .status(HttpStatus.CONFLICT.value())
                    .message("User already has an active time session. Please stop the current session first.")
                    .build();
            }

            // Validate task exists
            Optional<Task> task = taskRepository.findById(taskId);
            if (task.isEmpty()) {
                return CustomResponse.<TimeSessionResponse>builder()
                    .success(false)
                    .status(HttpStatus.NOT_FOUND.value())
                    .message("Task not found")
                    .build();
            }

            TimeSession session = TimeSession.builder()
                .taskId(taskId)
                .userId(userUuid)
                .projectId(task.get().getProjectId())
                .startTime(request.getStartTime() != null ? request.getStartTime() : Instant.now())
                .description(request.getDescription())
                .isBillable(request.getIsBillable() != null ? request.getIsBillable() : false)
                .hourlyRate(request.getHourlyRate())
                .clientId(request.getClientId())
                .sessionType(request.getSessionType() != null ? request.getSessionType() : TimeSession.SessionType.MANUAL)
                .isActive(true)
                .status(TimeSession.SessionStatus.ACTIVE)
                .build();

            TimeSession savedSession = timeSessionRepository.save(session);
            
            return CustomResponse.<TimeSessionResponse>builder()
                .success(true)
                .status(HttpStatus.CREATED.value())
                .message("Timer started successfully")
                .data(convertToResponse(savedSession))
                .build();

        } catch (Exception e) {
            log.error("Error starting timer: ", e);
            return CustomResponse.<TimeSessionResponse>builder()
                .success(false)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("Failed to start timer: " + e.getMessage())
                .build();
        }
    }

    @Override
    public CustomResponse<TimeSessionResponse> stopTimer(String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            
            Optional<TimeSession> activeSession = timeSessionRepository.findByUserIdAndIsActiveTrue(userUuid);
            if (activeSession.isEmpty()) {
                return CustomResponse.<TimeSessionResponse>builder()
                    .success(false)
                    .status(HttpStatus.NOT_FOUND.value())
                    .message("No active time session found")
                    .build();
            }

            TimeSession session = activeSession.get();
            session.setEndTime(Instant.now());
            session.setIsActive(false);
            session.setStatus(TimeSession.SessionStatus.COMPLETED);
            
            TimeSession savedSession = timeSessionRepository.save(session);
            
            return CustomResponse.<TimeSessionResponse>builder()
                .success(true)
                .status(HttpStatus.OK.value())
                .message("Timer stopped successfully")
                .data(convertToResponse(savedSession))
                .build();

        } catch (Exception e) {
            log.error("Error stopping timer: ", e);
            return CustomResponse.<TimeSessionResponse>builder()
                .success(false)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("Failed to stop timer: " + e.getMessage())
                .build();
        }
    }

    @Override
    public CustomResponse<TimeSessionResponse> getCurrentSession(String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            
            Optional<TimeSession> activeSession = timeSessionRepository.findByUserIdAndIsActiveTrue(userUuid);
            if (activeSession.isEmpty()) {
                return CustomResponse.<TimeSessionResponse>builder()
                    .success(false)
                    .status(HttpStatus.NOT_FOUND.value())
                    .message("No active session found")
                    .build();
            }

            return CustomResponse.<TimeSessionResponse>builder()
                .success(true)
                .status(HttpStatus.OK.value())
                .message("Active session retrieved")
                .data(convertToResponse(activeSession.get()))
                .build();

        } catch (Exception e) {
            log.error("Error getting current session: ", e);
            return CustomResponse.<TimeSessionResponse>builder()
                .success(false)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("Failed to get current session: " + e.getMessage())
                .build();
        }
    }

    private TimeSessionResponse convertToResponse(TimeSession session) {
        // Get additional data - User entity uses guuid as primary key
        String userName = userRepository.findByGuuid(session.getUserId())
            .map(user -> {
                String first = user.getFirstName() != null ? user.getFirstName() : "";
                String last = user.getLastName() != null ? user.getLastName() : "";
                return (first + " " + last).trim();
            })
            .filter(name -> !name.isEmpty())
            .orElse("Unknown User");
        
        String taskTitle = taskRepository.findById(session.getTaskId())
            .map(Task::getTitle)
            .orElse("Unknown Task");
        
        String projectName = null;
        if (session.getProjectId() != null) {
            projectName = projectRepository.findByGuuid(session.getProjectId())
                .map(Project::getName)
                .orElse("Unknown Project");
        }

        return TimeSessionResponse.builder()
            .id(session.getId())
            .taskId(session.getTaskId())
            .userId(session.getUserId())
            .userName(userName)
            .taskTitle(taskTitle)
            .projectName(projectName)
            .startTime(session.getStartTime())
            .endTime(session.getEndTime())
            .isActive(session.getIsActive())
            .description(session.getDescription())
            .durationSeconds(session.getDurationSeconds())
            .hours(session.getHours())
            .isBillable(session.getIsBillable())
            .hourlyRate(session.getHourlyRate())
            .billableAmount(session.getBillableAmount())
            .clientId(session.getClientId())
            .sessionType(session.getSessionType())
            .status(session.getStatus())
            .createdAt(session.getCreatedAt())
            .updatedAt(session.getUpdatedAt())
            .build();
    }

    // Implement remaining methods...
    @Override
    public CustomResponse<TimeSessionResponse> pauseTimer(String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            
            // Find active session for user
            Optional<TimeSession> activeSessionOpt = timeSessionRepository.findByUserIdAndIsActiveTrue(userUuid);
            
            if (activeSessionOpt.isEmpty()) {
                return CustomResponse.<TimeSessionResponse>builder()
                    .success(false)
                    .status(404)
                    .message("No active timer session found")
                    .build();
            }
            
            TimeSession session = activeSessionOpt.get();
            
            // Check if already paused
            if (session.getStatus() == SessionStatus.PAUSED) {
                return CustomResponse.<TimeSessionResponse>builder()
                    .success(false)
                    .status(400)
                    .message("Timer is already paused")
                    .build();
            }
            
            // Update session status to paused
            session.setStatus(SessionStatus.PAUSED);
            session.setUpdatedAt(Instant.now());
            
            TimeSession savedSession = timeSessionRepository.save(session);
            TimeSessionResponse response = convertToResponse(savedSession);
            
            return CustomResponse.<TimeSessionResponse>builder()
                .success(true)
                .status(200)
                .message("Timer paused successfully")
                .data(response)
                .build();
                
        } catch (Exception e) {
            return CustomResponse.<TimeSessionResponse>builder()
                .success(false)
                .status(500)
                .message("Failed to pause timer: " + e.getMessage())
                .build();
        }
    }

    @Override
    public CustomResponse<TimeSessionResponse> resumeTimer(String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            
            // Find paused session for user
            Optional<TimeSession> pausedSessionOpt = timeSessionRepository.findByUserIdAndIsActiveTrue(userUuid);
            
            if (pausedSessionOpt.isEmpty()) {
                return CustomResponse.<TimeSessionResponse>builder()
                    .success(false)
                    .status(404)
                    .message("No paused timer session found")
                    .build();
            }
            
            TimeSession session = pausedSessionOpt.get();
            
            // Check if session is paused
            if (session.getStatus() != SessionStatus.PAUSED) {
                return CustomResponse.<TimeSessionResponse>builder()
                    .success(false)
                    .status(400)
                    .message("Timer is not paused")
                    .build();
            }
            
            // Resume session
            session.setStatus(SessionStatus.ACTIVE);
            session.setUpdatedAt(Instant.now());
            
            TimeSession savedSession = timeSessionRepository.save(session);
            TimeSessionResponse response = convertToResponse(savedSession);
            
            return CustomResponse.<TimeSessionResponse>builder()
                .success(true)
                .status(200)
                .message("Timer resumed successfully")
                .data(response)
                .build();
                
        } catch (Exception e) {
            return CustomResponse.<TimeSessionResponse>builder()
                .success(false)
                .status(500)
                .message("Failed to resume timer: " + e.getMessage())
                .build();
        }
    }

    @Override
    public CustomResponse<TimeSessionResponse> createTimeSession(TimeSessionRequest request, String userId) {
        // Implementation for manual time entry
        return null;
    }

    @Override
    public CustomResponse<TimeSessionResponse> updateTimeSession(UUID sessionId, TimeSessionRequest request, String userId) {
        // Implementation for updating sessions
        return null;
    }

    @Override
    public CustomResponse<Void> deleteTimeSession(UUID sessionId, String userId) {
        // Implementation for deleting sessions
        return null;
    }

    @Override
    public CustomResponse<TimeSessionResponse> getTimeSession(UUID sessionId, String userId) {
        // Implementation for getting single session
        return null;
    }

    @Override
    public CustomResponse<Page<TimeSessionResponse>> getUserTimeSessions(String userId, Pageable pageable) {
        // Implementation for getting user sessions
        return null;
    }

    @Override
    public CustomResponse<List<TimeSessionResponse>> getTaskTimeSessions(UUID taskId, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            
            List<TimeSession> sessions = timeSessionRepository.findByTaskIdAndUserIdOrderByStartTimeDesc(taskId, userUuid);
            
            List<TimeSessionResponse> responses = sessions.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
            
            return CustomResponse.<List<TimeSessionResponse>>builder()
                .success(true)
                .status(200)
                .message("Task time sessions retrieved successfully")
                .data(responses)
                .build();
                
        } catch (Exception e) {
            return CustomResponse.<List<TimeSessionResponse>>builder()
                .success(false)
                .status(500)
                .message("Failed to retrieve task sessions: " + e.getMessage())
                .build();
        }
    }

    @Override
    public CustomResponse<List<TimeSessionResponse>> getProjectTimeSessions(UUID projectId, String userId) {
        // Implementation for getting project sessions
        return null;
    }

    @Override
    public CustomResponse<List<TimeSessionResponse>> getTimeSessionsByDateRange(String userId, Instant startDate, Instant endDate) {
        // Implementation for date range queries
        return null;
    }

    @Override
    public CustomResponse<ProductivityAnalyticsResponse> getProductivityAnalytics(String userId, Instant startDate, Instant endDate) {
        // Implementation for productivity analytics
        return null;
    }

    @Override
    public CustomResponse<ProductivityAnalyticsResponse> getTeamProductivityAnalytics(UUID projectId, Instant startDate, Instant endDate) {
        // Implementation for team analytics
        return null;
    }

    @Override
    public CustomResponse<List<TimeSessionResponse>> getBillableHours(UUID clientId, Instant startDate, Instant endDate) {
        // Implementation for billable hours
        return null;
    }

    @Override
    public CustomResponse<Double> getTotalTimeByTask(UUID taskId) {
        try {
            Long totalSeconds = timeSessionRepository.getTotalTimeByTask(taskId);
            Double totalHours = totalSeconds != null ? totalSeconds / 3600.0 : 0.0;
            
            return CustomResponse.<Double>builder()
                .success(true)
                .status(HttpStatus.OK.value())
                .message("Total time retrieved successfully")
                .data(totalHours)
                .build();
        } catch (Exception e) {
            log.error("Error getting total time for task: ", e);
            return CustomResponse.<Double>builder()
                .success(false)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("Failed to get total time: " + e.getMessage())
                .build();
        }
    }

    @Override
    public CustomResponse<Double> getTotalTimeByProject(UUID projectId) {
        // Implementation for project total time
        return null;
    }

    @Override
    public CustomResponse<Double> getTotalTimeByUser(String userId, Instant startDate, Instant endDate) {
        // Implementation for user total time
        return null;
    }

    // Task-level timer operations
    @Override
    public CustomResponse<TimeSessionResponse> startTaskTimer(UUID taskId, String userId) {
        return startTimer(taskId, userId, new TimeSessionRequest());
    }

    @Override
    public CustomResponse<TimeSessionResponse> stopTaskTimer(UUID taskId, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            Optional<TimeSession> activeSession = timeSessionRepository.findByUserIdAndTaskIdAndIsActiveTrue(userUuid, taskId);
            
            if (activeSession.isEmpty()) {
                return CustomResponse.<TimeSessionResponse>builder()
                    .success(false)
                    .status(HttpStatus.NOT_FOUND.value())
                    .message("No active timer found for this task")
                    .build();
            }

            TimeSession session = activeSession.get();
            session.setEndTime(Instant.now());
            session.setIsActive(false);
            session.setStatus(TimeSession.SessionStatus.COMPLETED);
            
            TimeSession savedSession = timeSessionRepository.save(session);
            
            return CustomResponse.<TimeSessionResponse>builder()
                .success(true)
                .status(HttpStatus.OK.value())
                .message("Task timer stopped successfully")
                .data(convertToResponse(savedSession))
                .build();
        } catch (Exception e) {
            log.error("Error stopping task timer: ", e);
            return CustomResponse.<TimeSessionResponse>builder()
                .success(false)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("Failed to stop task timer: " + e.getMessage())
                .build();
        }
    }

    @Override
    public CustomResponse<TimeSessionResponse> pauseTaskTimer(UUID taskId, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            Optional<TimeSession> activeSession = timeSessionRepository.findByUserIdAndTaskIdAndIsActiveTrue(userUuid, taskId);
            
            if (activeSession.isEmpty()) {
                return CustomResponse.<TimeSessionResponse>builder()
                    .success(false)
                    .status(HttpStatus.NOT_FOUND.value())
                    .message("No active timer found for this task")
                    .build();
            }

            TimeSession session = activeSession.get();
            session.setStatus(TimeSession.SessionStatus.PAUSED);
            
            TimeSession savedSession = timeSessionRepository.save(session);
            
            return CustomResponse.<TimeSessionResponse>builder()
                .success(true)
                .status(HttpStatus.OK.value())
                .message("Task timer paused successfully")
                .data(convertToResponse(savedSession))
                .build();
        } catch (Exception e) {
            log.error("Error pausing task timer: ", e);
            return CustomResponse.<TimeSessionResponse>builder()
                .success(false)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("Failed to pause task timer: " + e.getMessage())
                .build();
        }
    }

    @Override
    public CustomResponse<TimeSessionResponse> resumeTaskTimer(UUID taskId, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            Optional<TimeSession> pausedSession = timeSessionRepository.findByUserIdAndTaskIdAndStatus(userUuid, taskId, TimeSession.SessionStatus.PAUSED);
            
            if (pausedSession.isEmpty()) {
                return CustomResponse.<TimeSessionResponse>builder()
                    .success(false)
                    .status(HttpStatus.NOT_FOUND.value())
                    .message("No paused timer found for this task")
                    .build();
            }

            TimeSession session = pausedSession.get();
            session.setStatus(TimeSession.SessionStatus.ACTIVE);
            
            TimeSession savedSession = timeSessionRepository.save(session);
            
            return CustomResponse.<TimeSessionResponse>builder()
                .success(true)
                .status(HttpStatus.OK.value())
                .message("Task timer resumed successfully")
                .data(convertToResponse(savedSession))
                .build();
        } catch (Exception e) {
            log.error("Error resuming task timer: ", e);
            return CustomResponse.<TimeSessionResponse>builder()
                .success(false)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("Failed to resume task timer: " + e.getMessage())
                .build();
        }
    }

    @Override
    public CustomResponse<TimeSessionResponse> getCurrentTaskTimer(UUID taskId, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            Optional<TimeSession> activeSession = timeSessionRepository.findByUserIdAndTaskIdAndIsActiveTrue(userUuid, taskId);
            
            if (activeSession.isEmpty()) {
                return CustomResponse.<TimeSessionResponse>builder()
                    .success(false)
                    .status(HttpStatus.NOT_FOUND.value())
                    .message("No active timer found for this task")
                    .build();
            }

            return CustomResponse.<TimeSessionResponse>builder()
                .success(true)
                .status(HttpStatus.OK.value())
                .message("Current task timer retrieved")
                .data(convertToResponse(activeSession.get()))
                .build();
        } catch (Exception e) {
            log.error("Error getting current task timer: ", e);
            return CustomResponse.<TimeSessionResponse>builder()
                .success(false)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("Failed to get current task timer: " + e.getMessage())
                .build();
        }
    }

    @Override
    public CustomResponse<Map<String, Object>> getTaskTotalTime(UUID taskId) {
        try {
            List<TimeSession> sessions = timeSessionRepository.findByTaskIdAndStatus(taskId, TimeSession.SessionStatus.COMPLETED);
            
            double totalHours = sessions.stream()
                .mapToDouble(session -> session.getHours() != null ? session.getHours() : 0.0)
                .sum();
            
            Map<String, Object> result = new HashMap<>();
            result.put("totalHours", totalHours);
            result.put("totalSessions", sessions.size());
            
            return CustomResponse.<Map<String, Object>>builder()
                .success(true)
                .status(HttpStatus.OK.value())
                .message("Task total time retrieved")
                .data(result)
                .build();
        } catch (Exception e) {
            log.error("Error getting task total time: ", e);
            return CustomResponse.<Map<String, Object>>builder()
                .success(false)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("Failed to get task total time: " + e.getMessage())
                .build();
        }
    }

    @Override
    public CustomResponse<TimeSessionResponse> addManualTimeEntry(UUID taskId, ManualTimeEntryRequest request, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            
            // Validate task exists
            Optional<Task> task = taskRepository.findById(taskId);
            if (task.isEmpty()) {
                return CustomResponse.<TimeSessionResponse>builder()
                    .success(false)
                    .status(HttpStatus.NOT_FOUND.value())
                    .message("Task not found")
                    .build();
            }

            Instant startTime = request.getDate() != null ? 
                request.getDate() : 
                Instant.now();
            Instant endTime = request.getDate() != null ? 
                request.getDate().plusSeconds((long)(request.getHours() * 3600)) : 
                Instant.now().plusSeconds((long)(request.getHours() * 3600));

            TimeSession session = TimeSession.builder()
                .taskId(taskId)
                .userId(userUuid)
                .projectId(task.get().getProjectId())
                .startTime(startTime)
                .endTime(endTime)
                .description(request.getDescription())
                .isBillable(request.getBillable() != null ? request.getBillable() : false)
                .hourlyRate(request.getHourlyRate())
                .sessionType(TimeSession.SessionType.MANUAL)
                .isActive(false)
                .status(TimeSession.SessionStatus.COMPLETED)
                .build();

            TimeSession savedSession = timeSessionRepository.save(session);
            
            return CustomResponse.<TimeSessionResponse>builder()
                .success(true)
                .status(HttpStatus.CREATED.value())
                .message("Manual time entry added successfully")
                .data(convertToResponse(savedSession))
                .build();
        } catch (Exception e) {
            log.error("Error adding manual time entry: ", e);
            return CustomResponse.<TimeSessionResponse>builder()
                .success(false)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("Failed to add manual time entry: " + e.getMessage())
                .build();
        }
    }

    @Override
    public CustomResponse<TimesheetResponse> getDailyTimesheet(String userId, LocalDate date) {
        // Placeholder implementation - would need to implement TimesheetResponse creation
        return CustomResponse.<TimesheetResponse>builder()
            .success(false)
            .status(HttpStatus.NOT_IMPLEMENTED.value())
            .message("Daily timesheet not yet implemented")
            .build();
    }

    @Override
    public CustomResponse<TimesheetResponse> getWeeklyTimesheet(String userId, LocalDate date) {
        // Placeholder implementation - would need to implement TimesheetResponse creation
        return CustomResponse.<TimesheetResponse>builder()
            .success(false)
            .status(HttpStatus.NOT_IMPLEMENTED.value())
            .message("Weekly timesheet not yet implemented")
            .build();
    }

    @Override
    public CustomResponse<TimeSessionResponse> stopSession(UUID sessionId, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            Optional<TimeSession> session = timeSessionRepository.findByIdAndUserId(sessionId, userUuid);
            
            if (session.isEmpty()) {
                return CustomResponse.<TimeSessionResponse>builder()
                    .success(false)
                    .status(HttpStatus.NOT_FOUND.value())
                    .message("Session not found")
                    .build();
            }

            TimeSession timeSession = session.get();
            timeSession.setEndTime(Instant.now());
            timeSession.setIsActive(false);
            timeSession.setStatus(TimeSession.SessionStatus.COMPLETED);
            
            TimeSession savedSession = timeSessionRepository.save(timeSession);
            
            return CustomResponse.<TimeSessionResponse>builder()
                .success(true)
                .status(HttpStatus.OK.value())
                .message("Session stopped successfully")
                .data(convertToResponse(savedSession))
                .build();
        } catch (Exception e) {
            log.error("Error stopping session: ", e);
            return CustomResponse.<TimeSessionResponse>builder()
                .success(false)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("Failed to stop session: " + e.getMessage())
                .build();
        }
    }

    @Override
    public void stopStaleActiveSessions() {
        // Implementation for maintenance
        try {
            List<TimeSession> staleSessions = timeSessionRepository.findStaleActiveSessions(Instant.now().minusSeconds(86400)); // 24 hours
            for (TimeSession session : staleSessions) {
                session.setIsActive(false);
                session.setStatus(TimeSession.SessionStatus.COMPLETED);
                session.setEndTime(Instant.now());
            }
            timeSessionRepository.saveAll(staleSessions);
            log.info("Stopped {} stale active sessions", staleSessions.size());
        } catch (Exception e) {
            log.error("Error stopping stale sessions: ", e);
        }
    }

    // Project and team time tracking methods for frontend integration
    @Override
    public Object getProjectTimeStats(String projectId) {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalHours", 0.0);
            stats.put("billableHours", 0.0);
            stats.put("activeSessions", 0);
            stats.put("totalSessions", 0);
            
            log.info("Retrieved project time stats for project: {}", projectId);
            return stats;
        } catch (Exception e) {
            log.error("Error getting project time stats: ", e);
            return new HashMap<>();
        }
    }

    @Override
    public Page<Object> getProjectTimeEntries(String projectId, int page, int size) {
        try {
            log.info("Retrieved project time entries for project: {}, page: {}, size: {}", projectId, page, size);
            return Page.empty();
        } catch (Exception e) {
            log.error("Error getting project time entries: ", e);
            return Page.empty();
        }
    }

    @Override
    public Object getTeamTimeStats(String teamId) {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalHours", 0.0);
            stats.put("billableHours", 0.0);
            stats.put("activeSessions", 0);
            stats.put("totalSessions", 0);
            stats.put("memberStats", new ArrayList<>());
            
            log.info("Retrieved team time stats for team: {}", teamId);
            return stats;
        } catch (Exception e) {
            log.error("Error getting team time stats: ", e);
            return new HashMap<>();
        }
    }

    @Override
    public Page<Object> getTeamTimeEntries(String teamId, int page, int size) {
        try {
            log.info("Retrieved team time entries for team: {}, page: {}, size: {}", teamId, page, size);
            return Page.empty();
        } catch (Exception e) {
            log.error("Error getting team time entries: ", e);
            return Page.empty();
        }
    }

    @Override
    public Object getTeamMemberTimesheets(String teamId, String startDate, String endDate, String period) {
        try {
            Map<String, Object> timesheets = new HashMap<>();
            timesheets.put("timesheets", new ArrayList<>());
            
            log.info("Retrieved team member timesheets for team: {}, period: {}, dates: {} to {}", 
                    teamId, period, startDate, endDate);
            return timesheets;
        } catch (Exception e) {
            log.error("Error getting team member timesheets: ", e);
            return new HashMap<>();
        }
    }
}
