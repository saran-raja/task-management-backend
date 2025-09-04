package com.example.taskmanagement.controller;

import com.example.taskmanagement.dto.TimeEntryRequest;
import com.example.taskmanagement.dto.TimeEntryResponse;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.security.UserPrincipal;
import com.example.taskmanagement.service.TimeEntryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/time-entries")
@RequiredArgsConstructor
public class TimeEntryController {

    private final TimeEntryService timeEntryService;

    @PostMapping("/start/{taskId}")
    public ResponseEntity<CustomResponse<TimeEntryResponse>> startTimer(@PathVariable UUID taskId) {
        String userId = getCurrentUserId();
        CustomResponse<TimeEntryResponse> response = timeEntryService.startTimer(taskId, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping("/stop")
    public ResponseEntity<CustomResponse<TimeEntryResponse>> stopTimer() {
        String userId = getCurrentUserId();
        CustomResponse<TimeEntryResponse> response = timeEntryService.stopTimer(userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PostMapping
    public ResponseEntity<CustomResponse<TimeEntryResponse>> createTimeEntry(@Valid @RequestBody TimeEntryRequest request) {
        String userId = getCurrentUserId();
        CustomResponse<TimeEntryResponse> response = timeEntryService.createTimeEntry(request, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomResponse<TimeEntryResponse>> updateTimeEntry(
            @PathVariable UUID id, 
            @Valid @RequestBody TimeEntryRequest request) {
        String userId = getCurrentUserId();
        CustomResponse<TimeEntryResponse> response = timeEntryService.updateTimeEntry(id, request, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CustomResponse<Void>> deleteTimeEntry(@PathVariable UUID id) {
        String userId = getCurrentUserId();
        CustomResponse<Void> response = timeEntryService.deleteTimeEntry(id, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomResponse<TimeEntryResponse>> getTimeEntry(@PathVariable UUID id) {
        String userId = getCurrentUserId();
        CustomResponse<TimeEntryResponse> response = timeEntryService.getTimeEntry(id, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/task/{taskId}")
    public ResponseEntity<CustomResponse<Page<TimeEntryResponse>>> getTimeEntriesByTask(
            @PathVariable UUID taskId, 
            Pageable pageable) {
        CustomResponse<Page<TimeEntryResponse>> response = timeEntryService.getTimeEntriesByTask(taskId, pageable);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/user")
    public ResponseEntity<CustomResponse<Page<TimeEntryResponse>>> getTimeEntriesByUser(Pageable pageable) {
        String userId = getCurrentUserId();
        CustomResponse<Page<TimeEntryResponse>> response = timeEntryService.getTimeEntriesByUser(userId, pageable);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/task/{taskId}/total")
    public ResponseEntity<CustomResponse<Long>> getTotalTimeSpentOnTask(@PathVariable UUID taskId) {
        CustomResponse<Long> response = timeEntryService.getTotalTimeSpentOnTask(taskId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/user/total")
    public ResponseEntity<CustomResponse<Long>> getTotalTimeSpentByUser(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate) {
        String userId = getCurrentUserId();
        CustomResponse<Long> response = timeEntryService.getTotalTimeSpentByUser(userId, startDate, endDate);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/user/period")
    public ResponseEntity<CustomResponse<List<TimeEntryResponse>>> getTimeEntriesInPeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate) {
        String userId = getCurrentUserId();
        CustomResponse<List<TimeEntryResponse>> response = timeEntryService.getTimeEntriesInPeriod(userId, startDate, endDate);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/running")
    public ResponseEntity<CustomResponse<TimeEntryResponse>> getCurrentRunningTimer() {
        String userId = getCurrentUserId();
        CustomResponse<TimeEntryResponse> response = timeEntryService.getCurrentRunningTimer(userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/billable")
    public ResponseEntity<CustomResponse<List<TimeEntryResponse>>> getBillableTimeEntries(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate) {
        CustomResponse<List<TimeEntryResponse>> response = timeEntryService.getBillableTimeEntries(startDate, endDate);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    private String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userPrincipal.getUserId();
    }
}
