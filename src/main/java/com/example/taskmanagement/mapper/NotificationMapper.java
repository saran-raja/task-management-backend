package com.example.taskmanagement.mapper;

import com.example.taskmanagement.entity.Notification;
import com.example.taskmanagement.request.NotificationRequest;
import com.example.taskmanagement.response.NotificationResponse;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Mapper for converting between Notification entities and DTOs.
 */
@Component
public class NotificationMapper {

    /**
     * Converts a NotificationRequest to a new Notification entity.
     */
    public Notification toEntity(NotificationRequest request) {
        return Notification.builder()
                .userId(request.getUserId())
                .message(request.getMessage())
                .read(false) // New notifications are unread by default
                .createdAt(Instant.now())
                .build();
    }

    /**
     * Converts a Notification entity to a NotificationResponse DTO.
     */
    public NotificationResponse toResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .userId(notification.getUserId())
                .message(notification.getMessage())
                .read(notification.isRead())
                .createdAt(notification.getCreatedAt())
                .build();
    }

    /**
     * Updates a Notification entity from a NotificationRequest.
     * Note: Typically, notifications are not updated, but we provide this for completeness.
     */
    public void updateEntityFromRequest(NotificationRequest request, Notification notification) {
        if (request.getMessage() != null) {
            notification.setMessage(request.getMessage());
        }
        // We don't update userId as it shouldn't change
        // We don't update read status here - use markAsRead() on the entity
    }
}
