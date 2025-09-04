package com.example.taskmanagement.service;

import com.example.taskmanagement.entity.Permission;
import com.example.taskmanagement.dto.PermissionRequest;
import com.example.taskmanagement.response.CustomResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;
import java.util.UUID;

public interface PermissionService {
    CustomResponse<Page<Permission>> getAllPermissions(Pageable pageable, String search, String category);
    CustomResponse<Permission> getPermissionById(UUID id);
    CustomResponse<Permission> createPermission(PermissionRequest permissionRequest);
    CustomResponse<Permission> updatePermission(UUID id, PermissionRequest permissionRequest);
    CustomResponse<Void> deletePermission(UUID id);
    CustomResponse<Map<String, Object>> getPermissionsByCategory();
    CustomResponse<Map<String, Object>> getPermissionStats();
    CustomResponse<Page<Permission>> getPermissionsByResource(String resource, Pageable pageable);
}
