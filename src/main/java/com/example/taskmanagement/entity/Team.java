package com.example.taskmanagement.entity;

import com.example.taskmanagement.response.UserResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "teams")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Team {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    @ElementCollection
    private Set<UUID> members;
    
    private Instant createdAt;
    private Instant updatedAt;
    
    // Transient field for enhanced member details (not persisted to database)
    @Transient
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<UserResponse> memberDetails;
}
