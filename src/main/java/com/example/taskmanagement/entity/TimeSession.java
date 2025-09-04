package com.example.taskmanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.time.Duration;
import java.util.UUID;

@Entity
@Table(name = "time_sessions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeSession {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID taskId;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private Instant startTime;

    private Instant endTime;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    private String description;

    // Calculated duration in seconds
    private Long durationSeconds;

    // Billable tracking
    @Builder.Default
    private Boolean isBillable = false;

    private Double hourlyRate;

    private UUID projectId;

    private UUID clientId;

    // Session metadata
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private SessionType sessionType = SessionType.MANUAL;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private SessionStatus status = SessionStatus.ACTIVE;

    // Timestamps
    private Instant createdAt;
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
        // Calculate duration if session is ended
        if (endTime != null && startTime != null) {
            durationSeconds = Duration.between(startTime, endTime).getSeconds();
            isActive = false;
            status = SessionStatus.COMPLETED;
        }
    }

    // Helper methods
    public Duration getDuration() {
        if (endTime != null && startTime != null) {
            return Duration.between(startTime, endTime);
        } else if (startTime != null && isActive) {
            return Duration.between(startTime, Instant.now());
        }
        return Duration.ZERO;
    }

    public Double getHours() {
        return getDuration().getSeconds() / 3600.0;
    }

    public Double getBillableAmount() {
        if (isBillable && hourlyRate != null) {
            return getHours() * hourlyRate;
        }
        return 0.0;
    }

    public enum SessionType {
        MANUAL,     // Manually started/stopped
        AUTOMATIC,  // Auto-started when task status changes
        IMPORTED,   // Imported from external system
        WORK        // Legacy or new value for work sessions
    }

    public enum SessionStatus {
        ACTIVE,     // Currently running
        PAUSED,     // Temporarily paused
        COMPLETED,  // Finished
        CANCELLED   // Cancelled/deleted
    }
}
