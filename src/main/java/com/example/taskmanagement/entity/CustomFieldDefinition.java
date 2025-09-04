package com.example.taskmanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "custom_field_definitions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomFieldDefinition {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String fieldKey; // Unique identifier for the field

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FieldType fieldType;

    @Column(columnDefinition = "TEXT")
    private String options; // JSON string for select options, validation rules, etc.

    private String defaultValue;

    @Builder.Default
    private Boolean required = false;

    @Builder.Default
    private Boolean active = true;

    // Scope - can be global, project-specific, or user-specific
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private FieldScope scope = FieldScope.GLOBAL;

    private UUID projectId; // For project-specific fields
    private UUID createdBy; // For user-specific fields

    private Integer displayOrder;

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

    public enum FieldType {
        TEXT,           // Single line text
        TEXTAREA,       // Multi-line text
        NUMBER,         // Numeric input
        DECIMAL,        // Decimal number
        DATE,           // Date picker
        DATETIME,       // Date and time picker
        BOOLEAN,        // Checkbox
        SELECT,         // Dropdown with predefined options
        MULTISELECT,    // Multiple selection
        EMAIL,          // Email validation
        URL,            // URL validation
        PHONE,          // Phone number
        COLOR,          // Color picker
        FILE,           // File upload
        USER,           // User selection
        CURRENCY        // Currency amount
    }

    public enum FieldScope {
        GLOBAL,         // Available for all tasks
        PROJECT,        // Available for tasks in specific project
        USER            // Available for tasks created by specific user
    }
}
