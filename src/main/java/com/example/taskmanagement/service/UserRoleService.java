package com.example.taskmanagement.service;

import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.dto.RoleAssignmentRequest;
import com.example.taskmanagement.dto.BulkRoleAssignmentRequest;
import com.example.taskmanagement.response.CustomResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;
import java.util.UUID;

public interface UserRoleService {
    CustomResponse<Map<String, Object>> getUserRoles(UUID userId);
    CustomResponse<User> assignRolesToUser(RoleAssignmentRequest roleAssignmentRequest);
    CustomResponse<User> removeRolesFromUser(RoleAssignmentRequest roleAssignmentRequest);
    CustomResponse<User> replaceUserRoles(RoleAssignmentRequest roleAssignmentRequest);
    CustomResponse<Map<String, Object>> bulkRoleAssignment(BulkRoleAssignmentRequest bulkRequest);
    CustomResponse<Page<User>> getUsersByRole(UUID roleId, Pageable pageable);
    CustomResponse<Map<String, Object>> getRoleAssignmentStats();
    CustomResponse<Map<String, Object>> getUserPermissions(UUID userId);
    CustomResponse<Map<String, Object>> checkUserPermission(UUID userId, String permissionName);
}
