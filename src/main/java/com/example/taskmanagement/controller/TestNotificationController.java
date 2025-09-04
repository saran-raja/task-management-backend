package com.example.taskmanagement.controller;

import com.example.taskmanagement.entity.Notification;
import com.example.taskmanagement.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Test controller for triggering automatic notifications manually.
 * This is useful for testing the notification system.
 */
@Tag(name = "Test Notifications", description = "Endpoints for testing automatic notifications")
@RestController
@RequestMapping("/api/test/notifications")
@RequiredArgsConstructor
public class TestNotificationController {
    
    private final NotificationService notificationService;

    @Operation(
        summary = "Create a test task assignment notification",
        description = "Creates a test notification for task assignment to verify the notification system is working."
    )
    @PostMapping("/test-task-assignment")
    public ResponseEntity<String> createTestTaskAssignmentNotification() {
        try {
            String userId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            
            Notification notification = Notification.builder()
                .userId(UUID.fromString(userId))
                .message("Test: You have been assigned to task 'Sample Task' by System Admin")
                .type(Notification.NotificationType.TASK)
                .relatedEntityId(UUID.randomUUID()) // Random task ID for testing
                .relatedEntityType(Notification.RelatedEntityType.TASK)
                .createdAt(Instant.now())
                .read(false)
                .build();
                
            notificationService.createNotification(notification);
            
            return ResponseEntity.ok("Test task assignment notification created successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body("Failed to create test notification: " + e.getMessage());
        }
    }

    @Operation(
        summary = "Create a test status change notification",
        description = "Creates a test notification for task status change."
    )
    @PostMapping("/test-status-change")
    public ResponseEntity<String> createTestStatusChangeNotification() {
        try {
            String userId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            
            Notification notification = Notification.builder()
                .userId(UUID.fromString(userId))
                .message("Test: Task 'Sample Task' status changed from TODO to IN_PROGRESS")
                .type(Notification.NotificationType.TASK)
                .relatedEntityId(UUID.randomUUID()) // Random task ID for testing
                .relatedEntityType(Notification.RelatedEntityType.TASK)
                .createdAt(Instant.now())
                .read(false)
                .build();
                
            notificationService.createNotification(notification);
            
            return ResponseEntity.ok("Test status change notification created successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body("Failed to create test notification: " + e.getMessage());
        }
    }

    @Operation(
        summary = "Create a test reminder notification",
        description = "Creates a test notification for task due date reminder."
    )
    @PostMapping("/test-reminder")
    public ResponseEntity<String> createTestReminderNotification() {
        try {
            String userId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            
            Notification notification = Notification.builder()
                .userId(UUID.fromString(userId))
                .message("Test: Task 'Sample Task' is due soon!")
                .type(Notification.NotificationType.REMINDER)
                .relatedEntityId(UUID.randomUUID()) // Random task ID for testing
                .relatedEntityType(Notification.RelatedEntityType.TASK)
                .createdAt(Instant.now())
                .read(false)
                .build();
                
            notificationService.createNotification(notification);
            
            return ResponseEntity.ok("Test reminder notification created successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body("Failed to create test notification: " + e.getMessage());
        }
    }

    @Operation(
        summary = "Create multiple test notifications",
        description = "Creates multiple test notifications of different types for comprehensive testing."
    )
    @PostMapping("/test-multiple")
    public ResponseEntity<String> createMultipleTestNotifications() {
        try {
            String userId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            UUID userUuid = UUID.fromString(userId);
            
            // Task assignment notification
            Notification taskNotification = Notification.builder()
                .userId(userUuid)
                .message("You have been assigned to task 'Complete Project Documentation'")
                .type(Notification.NotificationType.TASK)
                .relatedEntityId(UUID.randomUUID())
                .relatedEntityType(Notification.RelatedEntityType.TASK)
                .createdAt(Instant.now())
                .read(false)
                .build();
            notificationService.createNotification(taskNotification);
            
            // Project notification
            Notification projectNotification = Notification.builder()
                .userId(userUuid)
                .message("You have been added to project 'Website Redesign'")
                .type(Notification.NotificationType.PROJECT)
                .relatedEntityId(UUID.randomUUID())
                .relatedEntityType(Notification.RelatedEntityType.PROJECT)
                .createdAt(Instant.now())
                .read(false)
                .build();
            notificationService.createNotification(projectNotification);
            
            // Team notification
            Notification teamNotification = Notification.builder()
                .userId(userUuid)
                .message("You have been added to team 'Development Team'")
                .type(Notification.NotificationType.TEAM)
                .relatedEntityId(UUID.randomUUID())
                .relatedEntityType(Notification.RelatedEntityType.TEAM)
                .createdAt(Instant.now())
                .read(false)
                .build();
            notificationService.createNotification(teamNotification);
            
            // System notification
            Notification systemNotification = Notification.builder()
                .userId(userUuid)
                .message("Welcome to the Task Management System!")
                .type(Notification.NotificationType.SYSTEM)
                .createdAt(Instant.now())
                .read(false)
                .build();
            notificationService.createNotification(systemNotification);
            
            return ResponseEntity.ok("Multiple test notifications created successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body("Failed to create test notifications: " + e.getMessage());
        }
    }
}
