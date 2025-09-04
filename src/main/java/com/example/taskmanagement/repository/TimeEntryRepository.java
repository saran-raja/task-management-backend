package com.example.taskmanagement.repository;

import com.example.taskmanagement.entity.TimeEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TimeEntryRepository extends JpaRepository<TimeEntry, UUID> {
    
    List<TimeEntry> findByTaskIdOrderByStartTimeDesc(UUID taskId);
    
    List<TimeEntry> findByUserIdOrderByStartTimeDesc(UUID userId);
    
    Page<TimeEntry> findByTaskId(UUID taskId, Pageable pageable);
    
    Page<TimeEntry> findByUserId(UUID userId, Pageable pageable);
    
    Optional<TimeEntry> findByUserIdAndIsRunningTrue(UUID userId);
    
    List<TimeEntry> findByTaskIdAndUserId(UUID taskId, UUID userId);
    
    @Query("SELECT SUM(te.durationMinutes) FROM TimeEntry te WHERE te.taskId = :taskId")
    Long getTotalTimeSpentOnTask(@Param("taskId") UUID taskId);
    
    @Query("SELECT SUM(te.durationMinutes) FROM TimeEntry te WHERE te.userId = :userId AND te.startTime >= :startDate AND te.startTime <= :endDate")
    Long getTotalTimeSpentByUserInPeriod(@Param("userId") UUID userId, @Param("startDate") Instant startDate, @Param("endDate") Instant endDate);
    
    @Query("SELECT SUM(te.durationMinutes) FROM TimeEntry te WHERE te.taskId = :taskId AND te.userId = :userId")
    Long getTotalTimeSpentByUserOnTask(@Param("taskId") UUID taskId, @Param("userId") UUID userId);
    
    @Query("SELECT te FROM TimeEntry te WHERE te.userId = :userId AND te.startTime >= :startDate AND te.startTime <= :endDate ORDER BY te.startTime DESC")
    List<TimeEntry> findTimeEntriesInPeriod(@Param("userId") UUID userId, @Param("startDate") Instant startDate, @Param("endDate") Instant endDate);
    
    @Query("SELECT te FROM TimeEntry te WHERE te.billable = true AND te.startTime >= :startDate AND te.startTime <= :endDate")
    List<TimeEntry> findBillableTimeEntriesInPeriod(@Param("startDate") Instant startDate, @Param("endDate") Instant endDate);
}
