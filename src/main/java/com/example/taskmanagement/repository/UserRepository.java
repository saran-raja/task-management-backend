package com.example.taskmanagement.repository;

import com.example.taskmanagement.entity.Role;
import com.example.taskmanagement.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    Optional<User> findByGuuid(UUID guuid);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    List<User> findByRolesContaining(Role role);
    Page<User> findByRoles_Id(UUID roleId, Pageable pageable);
}
