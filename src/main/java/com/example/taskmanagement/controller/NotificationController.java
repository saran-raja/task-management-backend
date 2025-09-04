package com.example.taskmanagement.controller;

import com.example.taskmanagement.entity.Notification;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.security.UserPrincipal;
import com.example.taskmanagement.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing user notifications.
 * Provides endpoints for retrieving, creating, and managing notifications.
 */
@Tag(name = "Notifications", description = "Endpoints for managing user notifications")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    @Operation(
        summary = "List all notifications for current user",
        description = "Retrieves all notifications for the currently authenticated user, ordered by creation date (newest first).",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved notifications")
        }
    )
    @GetMapping
    public ResponseEntity<CustomResponse<List<Notification>>> list() {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (!(principal instanceof UserPrincipal)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(CustomResponse.error("Authentication required", HttpStatus.UNAUTHORIZED));
            }
            
            String userId = ((UserPrincipal) principal).getUserId();
            CustomResponse<List<Notification>> response = notificationService.getNotifications(UUID.fromString(userId));
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error(
                    "Failed to retrieve notifications: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    new String[]{"NOTIF-ERR-011"}
                ));
        }
    }

    @Operation(
        summary = "Get a specific notification",
        description = "Retrieves a specific notification by its ID. Users can only access their own notifications.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved notification"),
            @ApiResponse(responseCode = "403", description = "Not authorized to access this notification"),
            @ApiResponse(responseCode = "404", description = "Notification not found")
        }
    )
    @GetMapping("/{id}")
    public ResponseEntity<CustomResponse<Notification>> get(
            @Parameter(description = "ID of the notification to retrieve", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id) {
        try {
            CustomResponse<Notification> response = notificationService.getNotification(id);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error(
                    "Failed to retrieve notification: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    new String[]{"NOTIF-ERR-012"}
                ));
        }
    }

    @Operation(
        summary = "Create a new notification",
        description = "Creates a new notification. Typically used by the system to notify users of events.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully created notification"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
        }
    )
    @PostMapping
    public ResponseEntity<CustomResponse<Notification>> create(
            @Parameter(description = "Notification details", required = true)
            @RequestBody Notification notification) {
        try {
            CustomResponse<Notification> response = notificationService.createNotification(notification);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error(
                    "Failed to create notification: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    new String[]{"NOTIF-ERR-013"}
                ));
        }
    }

    @Operation(
        summary = "Mark notification as read",
        description = "Marks a specific notification as read for the current user.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully marked notification as read"),
            @ApiResponse(responseCode = "403", description = "Not authorized to update this notification"),
            @ApiResponse(responseCode = "404", description = "Notification not found")
        }
    )
    @PostMapping("/{id}/read")
    public ResponseEntity<CustomResponse<Notification>> markAsRead(
            @Parameter(description = "ID of the notification to mark as read", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id) {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (!(principal instanceof UserPrincipal)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(CustomResponse.error("Authentication required", HttpStatus.UNAUTHORIZED));
            }
            
            String userId = ((UserPrincipal) principal).getUserId();
            CustomResponse<Notification> response = notificationService.markAsRead(id, UUID.fromString(userId));
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error(
                    "Failed to mark notification as read: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    new String[]{"NOTIF-ERR-014"}
                ));
        }
    }

    @Operation(
        summary = "Get notification preferences",
        description = "Retrieves the notification preferences for the current user.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved notification preferences")
        }
    )
    @GetMapping("/preferences")
    public ResponseEntity<CustomResponse<String>> getPreferences() {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (!(principal instanceof UserPrincipal)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(CustomResponse.error("Authentication required", HttpStatus.UNAUTHORIZED));
            }
            
            String userId = ((UserPrincipal) principal).getUserId();
            CustomResponse<String> response = notificationService.getPreferences(UUID.fromString(userId));
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error(
                    "Failed to retrieve notification preferences: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    new String[]{"PREF-ERR-006"}
                ));
        }
    }

    @Operation(
        summary = "Update notification preferences",
        description = "Updates the notification preferences for the current user.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully updated notification preferences")
        }
    )
    @PostMapping("/preferences")
    public ResponseEntity<CustomResponse<Void>> setPreferences(@RequestBody String preferences) {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (!(principal instanceof UserPrincipal)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(CustomResponse.error("Authentication required", HttpStatus.UNAUTHORIZED));
            }
            
            String userId = ((UserPrincipal) principal).getUserId();
            CustomResponse<Void> response = notificationService.setPreferences(UUID.fromString(userId), preferences);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error(
                    "Failed to update notification preferences: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    new String[]{"PREF-ERR-007"}
                ));
        }
    }

    @Operation(
        summary = "Mark all notifications as read",
        description = "Marks all notifications as read for the current user.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully marked all notifications as read")
        }
    )
    @PostMapping("/mark-all-read")
    public ResponseEntity<CustomResponse<Void>> markAllAsRead() {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (!(principal instanceof UserPrincipal)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(CustomResponse.error("Authentication required", HttpStatus.UNAUTHORIZED));
            }
            
            String userId = ((UserPrincipal) principal).getUserId();
            CustomResponse<Void> response = notificationService.markAllAsRead(UUID.fromString(userId));
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error(
                    "Failed to mark all notifications as read: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    new String[]{"NOTIF-ERR-024"}
                ));
        }
    }

    @Operation(
        summary = "Get unread notification count",
        description = "Retrieves the count of unread notifications for the current user.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved unread count")
        }
    )
    @GetMapping("/unread/count")
    public ResponseEntity<CustomResponse<Integer>> getUnreadCount() {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (!(principal instanceof UserPrincipal)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(CustomResponse.error("Authentication required", HttpStatus.UNAUTHORIZED));
            }
            
            String userId = ((UserPrincipal) principal).getUserId();
            CustomResponse<Integer> response = notificationService.getUnreadCount(UUID.fromString(userId));
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error(
                    "Failed to retrieve unread count: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    new String[]{"NOTIF-ERR-025"}
                ));
        }
    }

    @Operation(
        summary = "Delete a notification",
        description = "Deletes a specific notification for the current user.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully deleted notification"),
            @ApiResponse(responseCode = "403", description = "Not authorized to delete this notification"),
            @ApiResponse(responseCode = "404", description = "Notification not found")
        }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<CustomResponse<Void>> deleteNotification(
            @Parameter(description = "ID of the notification to delete", required = true)
            @PathVariable UUID id) {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (!(principal instanceof UserPrincipal)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(CustomResponse.error("Authentication required", HttpStatus.UNAUTHORIZED));
            }
            
            String userId = ((UserPrincipal) principal).getUserId();
            CustomResponse<Void> response = notificationService.deleteNotification(id, UUID.fromString(userId));
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error(
                    "Failed to delete notification: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    new String[]{"NOTIF-ERR-026"}
                ));
        }
    }

    @Operation(
        summary = "Delete all notifications",
        description = "Deletes all notifications for the current user. Optionally delete only read notifications.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully deleted notifications")
        }
    )
    @DeleteMapping
    public ResponseEntity<CustomResponse<Void>> deleteAllNotifications(
            @Parameter(description = "If true, only delete read notifications")
            @RequestParam(defaultValue = "false") boolean readOnly) {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (!(principal instanceof UserPrincipal)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(CustomResponse.error("Authentication required", HttpStatus.UNAUTHORIZED));
            }
            
            String userId = ((UserPrincipal) principal).getUserId();
            CustomResponse<Void> response = notificationService.deleteAllNotifications(UUID.fromString(userId), readOnly);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CustomResponse.error(
                    "Failed to delete notifications: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    new String[]{"NOTIF-ERR-027"}
                ));
        }
    }
}
