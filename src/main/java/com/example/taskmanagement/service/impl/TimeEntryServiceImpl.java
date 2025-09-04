package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.dto.TimeEntryRequest;
import com.example.taskmanagement.dto.TimeEntryResponse;
import com.example.taskmanagement.entity.TimeEntry;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.repository.TimeEntryRepository;
import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.service.TimeEntryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TimeEntryServiceImpl implements TimeEntryService {

    private final TimeEntryRepository timeEntryRepository;
    private final UserRepository userRepository;

    @Override
    public CustomResponse<TimeEntryResponse> startTimer(UUID taskId, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            
            // Check if user already has a running timer
            Optional<TimeEntry> existingTimer = timeEntryRepository.findByUserIdAndIsRunningTrue(userUuid);
            if (existingTimer.isPresent()) {
                return CustomResponse.error(
                    "You already have a running timer. Please stop it first.",
                    HttpStatus.BAD_REQUEST
                );
            }

            TimeEntry timeEntry = TimeEntry.builder()
                .taskId(taskId)
                .userId(userUuid)
                .startTime(Instant.now())
                .durationMinutes(0L)
                .isRunning(true)
                .type(TimeEntry.TimeEntryType.WORK)
                .billable(false)
                .build();

            TimeEntry savedEntry = timeEntryRepository.save(timeEntry);
            TimeEntryResponse response = mapToResponse(savedEntry);

            log.info("Timer started for user: {} on task: {}", userId, taskId);
            return CustomResponse.success(response, "Timer started successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error starting timer for user: {} on task: {}", userId, taskId, e);
            return CustomResponse.error("Failed to start timer: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<TimeEntryResponse> stopTimer(String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            
            Optional<TimeEntry> runningTimer = timeEntryRepository.findByUserIdAndIsRunningTrue(userUuid);
            if (runningTimer.isEmpty()) {
                return CustomResponse.error(
                    "No running timer found for user",
                    HttpStatus.NOT_FOUND
                );
            }

            TimeEntry timeEntry = runningTimer.get();
            Instant endTime = Instant.now();
            long durationMinutes = Duration.between(timeEntry.getStartTime(), endTime).toMinutes();

            timeEntry.setEndTime(endTime);
            timeEntry.setDurationMinutes(durationMinutes);
            timeEntry.setIsRunning(false);

            TimeEntry savedEntry = timeEntryRepository.save(timeEntry);
            TimeEntryResponse response = mapToResponse(savedEntry);

            log.info("Timer stopped for user: {}, duration: {} minutes", userId, durationMinutes);
            return CustomResponse.success(response, "Timer stopped successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error stopping timer for user: {}", userId, e);
            return CustomResponse.error("Failed to stop timer: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<TimeEntryResponse> createTimeEntry(TimeEntryRequest request, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);

            TimeEntry timeEntry = TimeEntry.builder()
                .taskId(request.getTaskId())
                .userId(userUuid)
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .durationMinutes(request.getDurationMinutes())
                .description(request.getDescription())
                .type(request.getType() != null ? request.getType() : TimeEntry.TimeEntryType.WORK)
                .billable(request.getBillable() != null ? request.getBillable() : false)
                .hourlyRate(request.getHourlyRate())
                .isRunning(false)
                .build();

            TimeEntry savedEntry = timeEntryRepository.save(timeEntry);
            TimeEntryResponse response = mapToResponse(savedEntry);

            log.info("Time entry created for user: {} on task: {}", userId, request.getTaskId());
            return CustomResponse.success(response, "Time entry created successfully", HttpStatus.CREATED);

        } catch (Exception e) {
            log.error("Error creating time entry for user: {}", userId, e);
            return CustomResponse.error("Failed to create time entry: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<TimeEntryResponse> updateTimeEntry(UUID id, TimeEntryRequest request, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            
            Optional<TimeEntry> optionalEntry = timeEntryRepository.findById(id);
            if (optionalEntry.isEmpty()) {
                return CustomResponse.error("Time entry not found", HttpStatus.NOT_FOUND);
            }

            TimeEntry timeEntry = optionalEntry.get();
            if (!timeEntry.getUserId().equals(userUuid)) {
                return CustomResponse.error("Unauthorized to update this time entry", HttpStatus.FORBIDDEN);
            }

            // Update fields
            if (request.getStartTime() != null) timeEntry.setStartTime(request.getStartTime());
            if (request.getEndTime() != null) timeEntry.setEndTime(request.getEndTime());
            if (request.getDurationMinutes() != null) timeEntry.setDurationMinutes(request.getDurationMinutes());
            if (request.getDescription() != null) timeEntry.setDescription(request.getDescription());
            if (request.getType() != null) timeEntry.setType(request.getType());
            if (request.getBillable() != null) timeEntry.setBillable(request.getBillable());
            if (request.getHourlyRate() != null) timeEntry.setHourlyRate(request.getHourlyRate());

            TimeEntry savedEntry = timeEntryRepository.save(timeEntry);
            TimeEntryResponse response = mapToResponse(savedEntry);

            return CustomResponse.success(response, "Time entry updated successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error updating time entry: {}", id, e);
            return CustomResponse.error("Failed to update time entry: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<Void> deleteTimeEntry(UUID id, String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            
            Optional<TimeEntry> optionalEntry = timeEntryRepository.findById(id);
            if (optionalEntry.isEmpty()) {
                return CustomResponse.error("Time entry not found", HttpStatus.NOT_FOUND);
            }

            TimeEntry timeEntry = optionalEntry.get();
            if (!timeEntry.getUserId().equals(userUuid)) {
                return CustomResponse.error("Unauthorized to delete this time entry", HttpStatus.FORBIDDEN);
            }

            timeEntryRepository.delete(timeEntry);
            return CustomResponse.success(null, "Time entry deleted successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error deleting time entry: {}", id, e);
            return CustomResponse.error("Failed to delete time entry: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<TimeEntryResponse> getTimeEntry(UUID id, String userId) {
        try {
            Optional<TimeEntry> optionalEntry = timeEntryRepository.findById(id);
            if (optionalEntry.isEmpty()) {
                return CustomResponse.error("Time entry not found", HttpStatus.NOT_FOUND);
            }

            TimeEntryResponse response = mapToResponse(optionalEntry.get());
            return CustomResponse.success(response, "Time entry retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving time entry: {}", id, e);
            return CustomResponse.error("Failed to retrieve time entry: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<Page<TimeEntryResponse>> getTimeEntriesByTask(UUID taskId, Pageable pageable) {
        try {
            Page<TimeEntry> timeEntries = timeEntryRepository.findByTaskId(taskId, pageable);
            Page<TimeEntryResponse> responses = timeEntries.map(this::mapToResponse);
            
            return CustomResponse.success(responses, "Time entries retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving time entries for task: {}", taskId, e);
            return CustomResponse.error("Failed to retrieve time entries: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<Page<TimeEntryResponse>> getTimeEntriesByUser(String userId, Pageable pageable) {
        try {
            UUID userUuid = UUID.fromString(userId);
            Page<TimeEntry> timeEntries = timeEntryRepository.findByUserId(userUuid, pageable);
            Page<TimeEntryResponse> responses = timeEntries.map(this::mapToResponse);
            
            return CustomResponse.success(responses, "Time entries retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving time entries for user: {}", userId, e);
            return CustomResponse.error("Failed to retrieve time entries: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<Long> getTotalTimeSpentOnTask(UUID taskId) {
        try {
            Long totalMinutes = timeEntryRepository.getTotalTimeSpentOnTask(taskId);
            return CustomResponse.success(totalMinutes != null ? totalMinutes : 0L, 
                "Total time retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving total time for task: {}", taskId, e);
            return CustomResponse.error("Failed to retrieve total time: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<Long> getTotalTimeSpentByUser(String userId, Instant startDate, Instant endDate) {
        try {
            UUID userUuid = UUID.fromString(userId);
            Long totalMinutes = timeEntryRepository.getTotalTimeSpentByUserInPeriod(userUuid, startDate, endDate);
            return CustomResponse.success(totalMinutes != null ? totalMinutes : 0L, 
                "Total time retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving total time for user: {}", userId, e);
            return CustomResponse.error("Failed to retrieve total time: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<List<TimeEntryResponse>> getTimeEntriesInPeriod(String userId, Instant startDate, Instant endDate) {
        try {
            UUID userUuid = UUID.fromString(userId);
            List<TimeEntry> timeEntries = timeEntryRepository.findTimeEntriesInPeriod(userUuid, startDate, endDate);
            List<TimeEntryResponse> responses = timeEntries.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
            
            return CustomResponse.success(responses, "Time entries retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving time entries for period", e);
            return CustomResponse.error("Failed to retrieve time entries: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<TimeEntryResponse> getCurrentRunningTimer(String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            Optional<TimeEntry> runningTimer = timeEntryRepository.findByUserIdAndIsRunningTrue(userUuid);
            
            if (runningTimer.isEmpty()) {
                return CustomResponse.success(null, "No running timer found", HttpStatus.OK);
            }

            TimeEntryResponse response = mapToResponse(runningTimer.get());
            return CustomResponse.success(response, "Running timer retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving running timer for user: {}", userId, e);
            return CustomResponse.error("Failed to retrieve running timer: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CustomResponse<List<TimeEntryResponse>> getBillableTimeEntries(Instant startDate, Instant endDate) {
        try {
            List<TimeEntry> timeEntries = timeEntryRepository.findBillableTimeEntriesInPeriod(startDate, endDate);
            List<TimeEntryResponse> responses = timeEntries.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
            
            return CustomResponse.success(responses, "Billable time entries retrieved successfully", HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving billable time entries", e);
            return CustomResponse.error("Failed to retrieve billable time entries: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private TimeEntryResponse mapToResponse(TimeEntry timeEntry) {
        String userName = getUserName(timeEntry.getUserId());
        String formattedDuration = formatDuration(timeEntry.getDurationMinutes());
        Double totalCost = calculateTotalCost(timeEntry);

        return TimeEntryResponse.builder()
            .id(timeEntry.getId())
            .taskId(timeEntry.getTaskId())
            .userId(timeEntry.getUserId())
            .userName(userName)
            .startTime(timeEntry.getStartTime())
            .endTime(timeEntry.getEndTime())
            .durationMinutes(timeEntry.getDurationMinutes())
            .description(timeEntry.getDescription())
            .type(timeEntry.getType())
            .billable(timeEntry.getBillable())
            .hourlyRate(timeEntry.getHourlyRate())
            .isRunning(timeEntry.getIsRunning())
            .createdAt(timeEntry.getCreatedAt())
            .updatedAt(timeEntry.getUpdatedAt())
            .formattedDuration(formattedDuration)
            .totalCost(totalCost)
            .build();
    }

    private String getUserName(UUID userId) {
        try {
            Optional<User> user = userRepository.findById(userId);
            if (user.isPresent()) {
                User u = user.get();
                return (u.getFirstName() != null ? u.getFirstName() : "") + 
                       (u.getLastName() != null ? " " + u.getLastName() : "");
            }
        } catch (Exception e) {
            log.warn("Could not fetch user name for ID: {}", userId);
        }
        return "Unknown User";
    }

    private String formatDuration(Long minutes) {
        if (minutes == null || minutes == 0) return "0m";
        
        long hours = minutes / 60;
        long remainingMinutes = minutes % 60;
        
        if (hours > 0) {
            return String.format("%dh %dm", hours, remainingMinutes);
        } else {
            return String.format("%dm", remainingMinutes);
        }
    }

    private Double calculateTotalCost(TimeEntry timeEntry) {
        if (timeEntry.getHourlyRate() != null && timeEntry.getDurationMinutes() != null) {
            double hours = timeEntry.getDurationMinutes() / 60.0;
            return hours * timeEntry.getHourlyRate();
        }
        return null;
    }
}
