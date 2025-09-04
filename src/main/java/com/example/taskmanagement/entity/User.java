package com.example.taskmanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.Set;

import com.example.taskmanagement.entity.common.BaseEntity;

/**
 * User entity representing an application user.
 * Extends BaseEntity for common fields (guuid, createdDate, modifiedDate).
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true, exclude = {"roles"})
@ToString(callSuper = true, exclude = {"roles"})
@Builder
public class User extends BaseEntity {
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(name = "first_name", length = 50)
    private String firstName;

    @Column(name = "last_name", length = 50)
    private String lastName;

    @Column(name = "avatar_url", length = 255)
    private String avatarUrl;

    @Column(name = "last_login")
    private Instant lastLogin;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_guuid", referencedColumnName = "guuid"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @com.fasterxml.jackson.annotation.JsonManagedReference
    private Set<Role> roles;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AccountStatus status = AccountStatus.ACTIVE;

    // Add method to update last login time
    public void updateLastLogin() {
        this.lastLogin = Instant.now();
    }

    public enum AccountStatus {
        ACTIVE, SUSPENDED, DELETED
    }
}
