package com.example.taskmanagement.entity;

import jakarta.persistence.*;
import lombok.Builder;

import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "roles")
@lombok.Data
@lombok.ToString(exclude = {"users", "permissions"})
@lombok.EqualsAndHashCode(exclude = {"users", "permissions"})
@lombok.Builder
@lombok.NoArgsConstructor
@lombok.AllArgsConstructor
public class Role {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name; // ADMIN, PROJECT_MANAGER, TEAM_MEMBER, GUEST

    @Column
    private String description;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "role_permissions",
        joinColumns = @JoinColumn(name = "role_id"),
        inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    private Set<Permission> permissions;
    @ManyToMany(mappedBy = "roles")
    @com.fasterxml.jackson.annotation.JsonBackReference
    private Set<User> users;
}
