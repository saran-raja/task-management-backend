package com.example.taskmanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "task_templates")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskTemplate {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String taskDescription;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Task.Status defaultStatus = Task.Status.TODO;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Task.Priority defaultPriority = Task.Priority.MEDIUM;

    private Double estimatedHours;

    @ElementCollection
    private Set<String> defaultTags;

    @Column(nullable = false)
    private UUID createdBy;

    private UUID projectId; // Optional: template can be project-specific

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private TemplateCategory category = TemplateCategory.GENERAL;

    @Builder.Default
    private Boolean isPublic = false; // Can be used by other users

    @Builder.Default
    private Boolean isActive = true;

    private Integer usageCount; // Track how often template is used

    private Instant createdAt;
    private Instant updatedAt;

    // Subtask templates
    @OneToMany(mappedBy = "parentTemplate", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TaskTemplate> subTaskTemplates;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_template_id")
    private TaskTemplate parentTemplate;

    // Custom fields for template
    @ElementCollection
    @CollectionTable(name = "task_template_custom_fields", joinColumns = @JoinColumn(name = "template_id"))
    private Set<CustomField> customFields;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
        if (usageCount == null) {
            usageCount = 0;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public enum TemplateCategory {
        GENERAL, DEVELOPMENT, DESIGN, TESTING, DOCUMENTATION, MEETING, REVIEW, BUG_FIX, FEATURE, MAINTENANCE
    }

    @Embeddable
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomField {
        private String name;
        private String type; // TEXT, NUMBER, DATE, BOOLEAN, SELECT
        private String defaultValue;
        private Boolean required;
        private String options; // For SELECT type, comma-separated values
    }
}
