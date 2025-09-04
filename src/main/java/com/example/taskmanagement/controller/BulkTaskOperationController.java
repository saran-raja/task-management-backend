package com.example.taskmanagement.controller;

import com.example.taskmanagement.dto.BulkTaskOperationRequest;
import com.example.taskmanagement.dto.BulkTaskOperationResponse;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.security.UserPrincipal;
import com.example.taskmanagement.service.BulkTaskOperationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tasks/bulk")
@RequiredArgsConstructor
public class BulkTaskOperationController {

    private final BulkTaskOperationService bulkTaskOperationService;

    @PostMapping("/operation")
    public ResponseEntity<CustomResponse<BulkTaskOperationResponse>> performBulkOperation(
            @Valid @RequestBody BulkTaskOperationRequest request) {
        String userId = getCurrentUserId();
        CustomResponse<BulkTaskOperationResponse> response = bulkTaskOperationService.performBulkOperation(request, userId);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    private String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userPrincipal.getUserId();
    }
}
