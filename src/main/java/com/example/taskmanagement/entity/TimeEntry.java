package com.example.taskmanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "time_entries")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeEntry {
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
    private Long durationMinutes; // Duration in minutes

    private String description;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private TimeEntryType type = TimeEntryType.WORK;

    @Builder.Default
    private Boolean billable = false;

    private Double hourlyRate;

    @Builder.Default
    private Boolean isRunning = false; // For active timers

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
    }

    public enum TimeEntryType {
        WORK, MEETING, RESEARCH, TESTING, DOCUMENTATION, REVIEW, BREAK
    }
}
