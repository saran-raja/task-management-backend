package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.entity.Notification;
import com.example.taskmanagement.exception.ResourceNotFoundException;
import com.example.taskmanagement.repository.NotificationRepository;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.service.NotificationService;
import com.example.taskmanagement.constants.ApiConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;
    // In-memory preferences store for demonstration
    private final Map<UUID, String> preferences = new ConcurrentHashMap<>();

    @Override
    @Transactional
    public CustomResponse<Notification> createNotification(Notification notification) {
        try {
            if (notification == null) {
                return CustomResponse.error(
                    "Notification data cannot be null",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"NOTIF-ERR-001"}
                );
            }
            
            notification.setId(null);
            notification.setCreatedAt(Instant.now());
            notification.setRead(false);
            
            Notification savedNotification = notificationRepository.save(notification);
            
            return CustomResponse.success(
                savedNotification,
                "Notification created successfully",
                HttpStatus.CREATED,
                "NOTIF-SUCC-001"
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to create notification: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"NOTIF-ERR-002"}
            );
        }
    }

    @Override
    public CustomResponse<List<Notification>> getNotifications(UUID userId) {
        try {
            if (userId == null) {
                return CustomResponse.error(
                    "User ID cannot be null",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"NOTIF-ERR-003"}
                );
            }
            
            List<Notification> notifications = notificationRepository.findByUserId(userId);
            boolean hasNotifications = notifications != null && !notifications.isEmpty();
            
            return CustomResponse.success(
                hasNotifications ? notifications : Collections.emptyList(),
                hasNotifications ? "Notifications retrieved successfully" : "No notifications found",
                HttpStatus.OK,
                hasNotifications ? "NOTIF-SUCC-002" : ApiConstants.COMMON_NOT_FOUND_C
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to retrieve notifications: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"NOTIF-ERR-004"}
            );
        }
    }

    @Override
    public CustomResponse<Notification> getNotification(UUID id) {
        try {
            if (id == null) {
                return CustomResponse.error(
                    "Notification ID cannot be null",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"NOTIF-ERR-005"}
                );
            }
            
            return notificationRepository.findById(id)
                .map(notification -> CustomResponse.success(
                    notification,
                    "Notification retrieved successfully",
                    HttpStatus.OK,
                    "NOTIF-SUCC-003"
                ))
                .orElseGet(() -> CustomResponse.error(
                    "Notification not found with id: " + id,
                    HttpStatus.NOT_FOUND,
                    new String[]{"NOTIF-ERR-006"}
                ));
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to retrieve notification: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"NOTIF-ERR-007"}
            );
        }
    }

    @Override
    @Transactional
    public CustomResponse<Notification> markAsRead(UUID id, UUID userId) {
        try {
            if (id == null || userId == null) {
                return CustomResponse.error(
                    "Notification ID and User ID cannot be null",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"NOTIF-ERR-008"}
                );
            }
            
            Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + id));
                
            if (!notification.getUserId().equals(userId)) {
                return CustomResponse.error(
                    "You don't have permission to mark this notification as read",
                    HttpStatus.FORBIDDEN,
                    new String[]{ApiConstants.COMMON_ACCESS_DENIED_C}
                );
            }
            
            if (notification.isRead()) {
                return CustomResponse.success(
                    notification,
                    "Notification is already marked as read",
                    HttpStatus.OK,
                    "NOTIF-SUCC-004"
                );
            }
            
            notification.setRead(true);
            Notification updatedNotification = notificationRepository.save(notification);
            
            return CustomResponse.success(
                updatedNotification,
                "Notification marked as read successfully",
                HttpStatus.OK,
                "NOTIF-SUCC-005"
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND,
                new String[]{"NOTIF-ERR-009"}
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to mark notification as read: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"NOTIF-ERR-010"}
            );
        }
    }

    @Override
    public CustomResponse<Void> setPreferences(UUID userId, String preferencesJson) {
        try {
            if (userId == null) {
                return CustomResponse.error(
                    "User ID cannot be null",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"PREF-ERR-001"}
                );
            }
            
            if (preferencesJson == null) {
                return CustomResponse.error(
                    "Preferences JSON cannot be null",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"PREF-ERR-002"}
                );
            }
            
            preferences.put(userId, preferencesJson);
            
            return CustomResponse.success(
                null,
                "Notification preferences updated successfully",
                HttpStatus.OK,
                "PREF-SUCC-001"
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to update notification preferences: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"PREF-ERR-003"}
            );
        }
    }

    @Override
    public CustomResponse<String> getPreferences(UUID userId) {
        try {
            if (userId == null) {
                return CustomResponse.error(
                    "User ID cannot be null",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"PREF-ERR-004"}
                );
            }
            
            String userPreferences = preferences.getOrDefault(userId, "{}");
            boolean hasPreferences = !"{}".equals(userPreferences);
            
            return CustomResponse.success(
                userPreferences,
                hasPreferences ? "Preferences retrieved successfully" : "No preferences found",
                HttpStatus.OK,
                hasPreferences ? "PREF-SUCC-002" : ApiConstants.COMMON_NOT_FOUND_C
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to retrieve notification preferences: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"PREF-ERR-005"}
            );
        }
    }

    @Override
    @Transactional
    public CustomResponse<Void> markAllAsRead(UUID userId) {
        try {
            if (userId == null) {
                return CustomResponse.error(
                    "User ID cannot be null",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"NOTIF-ERR-015"}
                );
            }
            
            List<Notification> userNotifications = notificationRepository.findByUserId(userId);
            int updatedCount = 0;
            
            for (Notification notification : userNotifications) {
                if (!notification.isRead()) {
                    notification.setRead(true);
                    notificationRepository.save(notification);
                    updatedCount++;
                }
            }
            
            return CustomResponse.success(
                null,
                String.format("Marked %d notifications as read", updatedCount),
                HttpStatus.OK,
                "NOTIF-SUCC-006"
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to mark all notifications as read: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"NOTIF-ERR-016"}
            );
        }
    }

    @Override
    public CustomResponse<Integer> getUnreadCount(UUID userId) {
        try {
            if (userId == null) {
                return CustomResponse.error(
                    "User ID cannot be null",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"NOTIF-ERR-017"}
                );
            }
            
            List<Notification> userNotifications = notificationRepository.findByUserId(userId);
            int unreadCount = (int) userNotifications.stream()
                .filter(notification -> !notification.isRead())
                .count();
            
            return CustomResponse.success(
                unreadCount,
                "Unread count retrieved successfully",
                HttpStatus.OK,
                "NOTIF-SUCC-007"
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to retrieve unread count: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"NOTIF-ERR-018"}
            );
        }
    }

    @Override
    @Transactional
    public CustomResponse<Void> deleteNotification(UUID id, UUID userId) {
        try {
            if (id == null || userId == null) {
                return CustomResponse.error(
                    "Notification ID and User ID cannot be null",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"NOTIF-ERR-019"}
                );
            }
            
            Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + id));
                
            if (!notification.getUserId().equals(userId)) {
                return CustomResponse.error(
                    "You don't have permission to delete this notification",
                    HttpStatus.FORBIDDEN,
                    new String[]{ApiConstants.COMMON_ACCESS_DENIED_C}
                );
            }
            
            notificationRepository.delete(notification);
            
            return CustomResponse.success(
                null,
                "Notification deleted successfully",
                HttpStatus.OK,
                "NOTIF-SUCC-008"
            );
        } catch (ResourceNotFoundException e) {
            return CustomResponse.error(
                e.getMessage(),
                HttpStatus.NOT_FOUND,
                new String[]{"NOTIF-ERR-020"}
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to delete notification: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"NOTIF-ERR-021"}
            );
        }
    }

    @Override
    @Transactional
    public CustomResponse<Void> deleteAllNotifications(UUID userId, boolean readOnly) {
        try {
            if (userId == null) {
                return CustomResponse.error(
                    "User ID cannot be null",
                    HttpStatus.BAD_REQUEST,
                    new String[]{"NOTIF-ERR-022"}
                );
            }
            
            List<Notification> userNotifications = notificationRepository.findByUserId(userId);
            List<Notification> toDelete;
            
            if (readOnly) {
                toDelete = userNotifications.stream()
                    .filter(Notification::isRead)
                    .toList();
            } else {
                toDelete = userNotifications;
            }
            
            notificationRepository.deleteAll(toDelete);
            
            String message = readOnly 
                ? String.format("Deleted %d read notifications", toDelete.size())
                : String.format("Deleted %d notifications", toDelete.size());
            
            return CustomResponse.success(
                null,
                message,
                HttpStatus.OK,
                "NOTIF-SUCC-009"
            );
        } catch (Exception e) {
            return CustomResponse.error(
                "Failed to delete notifications: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                new String[]{"NOTIF-ERR-023"}
            );
        }
    }
}
