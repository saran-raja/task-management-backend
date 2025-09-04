package com.example.taskmanagement.service;

import com.example.taskmanagement.entity.Role;
import com.example.taskmanagement.dto.RoleRequest;
import com.example.taskmanagement.response.CustomResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

public interface RoleService {
    CustomResponse<Page<Role>> getAllRoles(Pageable pageable, String search, String status);
    CustomResponse<Role> getRoleById(UUID id);
    CustomResponse<Role> createRole(RoleRequest roleRequest);
    CustomResponse<Role> updateRole(UUID id, RoleRequest roleRequest);
    CustomResponse<Void> deleteRole(UUID id);
    CustomResponse<Map<String, Object>> getAllPermissions();
    CustomResponse<Map<String, Object>> getRoleStats();
    CustomResponse<Role> updateRolePermissions(UUID id, Set<UUID> permissionIds);
    CustomResponse<Role> toggleRoleStatus(UUID id);
}
