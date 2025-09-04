package com.example.taskmanagement.entity;

import com.example.taskmanagement.entity.common.BaseEntity;
import com.example.taskmanagement.entity.enums.ProjectStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Project entity representing a project in the system.
 */
@Entity
@Table(name = "projects")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class Project extends BaseEntity {
    
    @Column(nullable = false, unique = true)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    private ProjectStatus status;

    @Column(name = "start_date")
    private Instant startDate;

    @Column(name = "end_date")
    private Instant endDate;

    @Column(nullable = false)
    private UUID owner;

    @ElementCollection
    @CollectionTable(
        name = "project_team_members",
        joinColumns = @JoinColumn(name = "project_id")
    )
    @Column(name = "user_id")
    private Set<UUID> team;
}
