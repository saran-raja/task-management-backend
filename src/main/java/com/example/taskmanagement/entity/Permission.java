package com.example.taskmanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "permissions")
@Data
@ToString(exclude = {"roles"})
@EqualsAndHashCode(exclude = {"roles"})
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Permission {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name; // e.g., PROJECT_CREATE, TASK_ASSIGN, etc.

    @Column(length = 500)
    private String description; // Human-readable description of the permission

    @Column(nullable = false)
    private String category; // e.g., USERS, PROJECTS, TASKS, TEAMS, REPORTS, ADMIN

    @Column(nullable = false)
    private String resource; // e.g., USER, PROJECT, TASK, TEAM, REPORT

    @Column(nullable = false)
    private String action; // e.g., CREATE, READ, UPDATE, DELETE, ASSIGN, MANAGE

    @ManyToMany(mappedBy = "permissions")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Set<Role> roles;
}
