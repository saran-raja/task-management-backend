package com.example.taskmanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.HashSet;

@Entity
@Table(name = "tasks")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Task {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_task_id")
    private Task parentTask;

    @OneToMany(mappedBy = "parentTask", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Task> subTasks;

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Status status = Status.TODO;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Priority priority = Priority.MEDIUM;

    private Instant dueDate;
    private Double estimatedHours;
    private Double actualHours;

    @Column(nullable = false)
    private UUID createdBy;

    private UUID assignedTo;
    
    // Multiple assignees support
    @ElementCollection
    @CollectionTable(name = "task_assignees", joinColumns = @JoinColumn(name = "task_id"))
    @Column(name = "assignee_id")
    @Builder.Default
    private Set<UUID> assignees = new HashSet<>();
    private UUID projectId;

    @ElementCollection
    private Set<String> tags;

    // For attachments, store as list of URLs or filenames for now
    @ElementCollection
    private Set<String> attachments;

    private Instant createdAt;
    private Instant updatedAt;

    // Template fields
    @Builder.Default
    private Boolean isTemplate = false;
    private String templateName;
    private String templateDescription;

    // Recurring task fields
    @Builder.Default
    private Boolean isRecurring = false;
    private String recurrencePattern; // e.g. DAILY, WEEKLY, MONTHLY, CRON, etc.
    private Integer recurrenceInterval; // e.g. every 2 days
    private Instant recurrenceEndDate;

    // Task dependencies: this task depends on others
    @ManyToMany
    @JoinTable(name = "task_dependencies", joinColumns = @JoinColumn(name = "task_id"), inverseJoinColumns = @JoinColumn(name = "depends_on_task_id"))
    private Set<Task> dependencies;

    public enum Status {
        TODO, IN_PROGRESS, IN_REVIEW, DONE, BLOCKED, CANCELLED
    }

    public enum Priority {
        LOW, MEDIUM, HIGH, CRITICAL
    }
}
