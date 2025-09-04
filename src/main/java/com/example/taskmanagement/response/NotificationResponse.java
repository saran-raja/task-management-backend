package com.example.taskmanagement.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class NotificationResponse {
    private UUID id;
    private UUID userId;
    private String message;
    private boolean read;
    private Instant createdAt;
}
