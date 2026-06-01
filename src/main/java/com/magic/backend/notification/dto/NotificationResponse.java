package com.magic.backend.notification.dto;

import com.magic.backend.notification.entity.NotificationType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class NotificationResponse {
    private UUID id;
    private String title;
    private String message;
    private NotificationType type;
    private boolean isRead;
    private UUID referenceId;
    private LocalDateTime createdAt;
}
