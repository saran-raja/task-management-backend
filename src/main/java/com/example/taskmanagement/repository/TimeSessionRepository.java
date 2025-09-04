package com.example.taskmanagement.repository;

import com.example.taskmanagement.entity.TimeSession;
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
public interface TimeSessionRepository extends JpaRepository<TimeSession, UUID> {

    // Find active session for user
    Optional<TimeSession> findByUserIdAndIsActiveTrue(UUID userId);

    // Find active session for specific task and user
    Optional<TimeSession> findByTaskIdAndUserIdAndIsActiveTrue(UUID taskId, UUID userId);

    // Find all sessions for a task
    List<TimeSession> findByTaskIdOrderByStartTimeDesc(UUID taskId);
    
    // Find sessions for a task by specific user
    List<TimeSession> findByTaskIdAndUserIdOrderByStartTimeDesc(UUID taskId, UUID userId);

    // Find all sessions for a user
    Page<TimeSession> findByUserIdOrderByStartTimeDesc(UUID userId, Pageable pageable);

    // Find sessions by project
    List<TimeSession> findByProjectIdOrderByStartTimeDesc(UUID projectId);

    // Find sessions by date range
    @Query("SELECT ts FROM TimeSession ts WHERE ts.userId = :userId AND ts.startTime >= :startDate AND ts.startTime <= :endDate ORDER BY ts.startTime DESC")
    List<TimeSession> findByUserIdAndDateRange(@Param("userId") UUID userId, 
                                               @Param("startDate") Instant startDate, 
                                               @Param("endDate") Instant endDate);

    // Find billable sessions
    @Query("SELECT ts FROM TimeSession ts WHERE ts.isBillable = true AND ts.clientId = :clientId AND ts.startTime >= :startDate AND ts.startTime <= :endDate")
    List<TimeSession> findBillableSessionsByClientAndDateRange(@Param("clientId") UUID clientId,
                                                               @Param("startDate") Instant startDate,
                                                               @Param("endDate") Instant endDate);

    // Analytics queries
    @Query("SELECT SUM(ts.durationSeconds) FROM TimeSession ts WHERE ts.userId = :userId AND ts.startTime >= :startDate AND ts.startTime <= :endDate")
    Long getTotalTimeByUserAndDateRange(@Param("userId") UUID userId,
                                        @Param("startDate") Instant startDate,
                                        @Param("endDate") Instant endDate);

    @Query("SELECT SUM(ts.durationSeconds) FROM TimeSession ts WHERE ts.taskId = :taskId")
    Long getTotalTimeByTask(@Param("taskId") UUID taskId);

    @Query("SELECT SUM(ts.durationSeconds) FROM TimeSession ts WHERE ts.projectId = :projectId")
    Long getTotalTimeByProject(@Param("projectId") UUID projectId);

    // Productivity analytics
    @Query("SELECT DATE(ts.startTime) as date, SUM(ts.durationSeconds) as totalSeconds FROM TimeSession ts WHERE ts.userId = :userId AND ts.startTime >= :startDate AND ts.startTime <= :endDate GROUP BY DATE(ts.startTime) ORDER BY date")
    List<Object[]> getDailyTimeByUser(@Param("userId") UUID userId,
                                      @Param("startDate") Instant startDate,
                                      @Param("endDate") Instant endDate);

    // Billable hours calculation
    @Query("SELECT SUM(ts.durationSeconds * ts.hourlyRate / 3600) FROM TimeSession ts WHERE ts.isBillable = true AND ts.clientId = :clientId AND ts.startTime >= :startDate AND ts.startTime <= :endDate")
    Double getTotalBillableAmountByClient(@Param("clientId") UUID clientId,
                                          @Param("startDate") Instant startDate,
                                          @Param("endDate") Instant endDate);

    // Team analytics
    @Query("SELECT ts.userId, SUM(ts.durationSeconds) FROM TimeSession ts WHERE ts.projectId = :projectId AND ts.startTime >= :startDate AND ts.startTime <= :endDate GROUP BY ts.userId")
    List<Object[]> getTeamTimeByProject(@Param("projectId") UUID projectId,
                                        @Param("startDate") Instant startDate,
                                        @Param("endDate") Instant endDate);

    // Count active sessions
    long countByIsActiveTrue();

    // Find sessions that need to be auto-stopped (running for more than X hours)
    @Query("SELECT ts FROM TimeSession ts WHERE ts.isActive = true AND ts.startTime < :cutoffTime")
    List<TimeSession> findStaleActiveSessions(@Param("cutoffTime") Instant cutoffTime);

    // Additional methods for task-level timer operations
    Optional<TimeSession> findByUserIdAndTaskIdAndIsActiveTrue(UUID userId, UUID taskId);
    
    Optional<TimeSession> findByUserIdAndTaskIdAndStatus(UUID userId, UUID taskId, TimeSession.SessionStatus status);
    
    List<TimeSession> findByTaskIdAndStatus(UUID taskId, TimeSession.SessionStatus status);
    
    Optional<TimeSession> findByIdAndUserId(UUID id, UUID userId);
}
