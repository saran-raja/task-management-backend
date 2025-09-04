package com.example.taskmanagement.entity.common;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

/**
 * Base entity class that provides common fields for all JPA entities.
 * All entities should extend this class to maintain consistency across the
 * application.
 */
@MappedSuperclass
@Getter
@Setter
public abstract class BaseEntity {

    /**
     * Global Unique Identifier for the entity.
     * This is not the primary key but serves as a business key.
     */
    @Id
    @UuidGenerator
    @Column(name = "guuid", nullable = false, unique = true, updatable = false)
    private UUID guuid;

    /**
     * The timestamp when the entity was created.
     * Automatically set when the entity is first persisted.
     */
    @CreationTimestamp
    @Column(name = "created_date", nullable = false, updatable = false)
    private Instant createdDate;

    /**
     * The timestamp when the entity was last modified.
     * Automatically updated when the entity is modified.
     */
    @UpdateTimestamp
    @Column(name = "modified_date")
    private Instant modifiedDate;
}
