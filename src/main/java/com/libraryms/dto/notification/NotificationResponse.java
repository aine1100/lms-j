package com.libraryms.dto.notification;

import com.libraryms.enums.NotificationType;
import com.libraryms.models.Notification;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "In-app notification")
public record NotificationResponse(
        @Schema(description = "Notification ID", example = "1")
        Long id,
        @Schema(description = "Short title", example = "Book due soon")
        String title,
        @Schema(description = "Notification body")
        String message,
        @Schema(description = "Notification category", example = "DUE_REMINDER")
        NotificationType type,
        @Schema(description = "Whether the user has read this notification", example = "false")
        boolean read,
        @Schema(description = "When the notification was created")
        LocalDateTime createdAt,
        @Schema(description = "When the notification was marked read")
        LocalDateTime readAt
) {
    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.isRead(),
                notification.getCreatedAt(),
                notification.getReadAt()
        );
    }
}
