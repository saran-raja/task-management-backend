package com.example.taskmanagement.service;

import com.example.taskmanagement.dto.TimeEntryRequest;
import com.example.taskmanagement.dto.TimeEntryResponse;
import com.example.taskmanagement.response.CustomResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface TimeEntryService {
    
    CustomResponse<TimeEntryResponse> startTimer(UUID taskId, String userId);
    
    CustomResponse<TimeEntryResponse> stopTimer(String userId);
    
    CustomResponse<TimeEntryResponse> createTimeEntry(TimeEntryRequest request, String userId);
    
    CustomResponse<TimeEntryResponse> updateTimeEntry(UUID id, TimeEntryRequest request, String userId);
    
    CustomResponse<Void> deleteTimeEntry(UUID id, String userId);
    
    CustomResponse<TimeEntryResponse> getTimeEntry(UUID id, String userId);
    
    CustomResponse<Page<TimeEntryResponse>> getTimeEntriesByTask(UUID taskId, Pageable pageable);
    
    CustomResponse<Page<TimeEntryResponse>> getTimeEntriesByUser(String userId, Pageable pageable);
    
    CustomResponse<Long> getTotalTimeSpentOnTask(UUID taskId);
    
    CustomResponse<Long> getTotalTimeSpentByUser(String userId, Instant startDate, Instant endDate);
    
    CustomResponse<List<TimeEntryResponse>> getTimeEntriesInPeriod(String userId, Instant startDate, Instant endDate);
    
    CustomResponse<TimeEntryResponse> getCurrentRunningTimer(String userId);
    
    CustomResponse<List<TimeEntryResponse>> getBillableTimeEntries(Instant startDate, Instant endDate);
}
