package com.example.taskmanagement.service;

import com.example.taskmanagement.entity.Notification;
import com.example.taskmanagement.response.CustomResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for managing notifications and user preferences.
 */
public interface NotificationService {
    /**
     * Create a new notification
     * @param notification The notification to create
     * @return CustomResponse containing the created notification
     */
    CustomResponse<Notification> createNotification(Notification notification);
    
    /**
     * Get all notifications for a user
     * @param userId The ID of the user
     * @return CustomResponse containing the list of notifications
     */
    CustomResponse<List<Notification>> getNotifications(UUID userId);
    
    /**
     * Get a notification by ID
     * @param id The ID of the notification
     * @return CustomResponse containing the notification if found
     */
    CustomResponse<Notification> getNotification(UUID id);
    
    /**
     * Mark a notification as read
     * @param id The ID of the notification
     * @param userId The ID of the user marking the notification as read
     * @return CustomResponse containing the updated notification
     */
    CustomResponse<Notification> markAsRead(UUID id, UUID userId);
    
    /**
     * Set notification preferences for a user
     * @param userId The ID of the user
     * @param preferencesJson The notification preferences as a JSON string
     * @return CustomResponse indicating success or failure
     */
    CustomResponse<Void> setPreferences(UUID userId, String preferencesJson);
    
    /**
     * Get notification preferences for a user
     * @param userId The ID of the user
     * @return CustomResponse containing the user's preferences as a JSON string
     */
    CustomResponse<String> getPreferences(UUID userId);
    
    /**
     * Mark all notifications as read for a user
     * @param userId The ID of the user
     * @return CustomResponse indicating success or failure
     */
    CustomResponse<Void> markAllAsRead(UUID userId);
    
    /**
     * Get unread notification count for a user
     * @param userId The ID of the user
     * @return CustomResponse containing the unread count
     */
    CustomResponse<Integer> getUnreadCount(UUID userId);
    
    /**
     * Delete a notification
     * @param id The ID of the notification
     * @param userId The ID of the user requesting deletion
     * @return CustomResponse indicating success or failure
     */
    CustomResponse<Void> deleteNotification(UUID id, UUID userId);
    
    /**
     * Delete all notifications for a user
     * @param userId The ID of the user
     * @param readOnly If true, only delete read notifications
     * @return CustomResponse indicating success or failure
     */
    CustomResponse<Void> deleteAllNotifications(UUID userId, boolean readOnly);
}
