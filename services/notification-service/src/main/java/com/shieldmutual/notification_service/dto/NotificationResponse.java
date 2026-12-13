package com.shieldmutual.notification_service.dto;

import com.shieldmutual.notification_service.entity.Notification;
import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        String claimId,
        String recipient,
        String message,
        String notificationType,
        String status,
        LocalDateTime createdAt
) {
    public static NotificationResponse fromEntity(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getClaimId(),
                notification.getRecipient(),
                notification.getMessage(),
                notification.getNotificationType(),
                notification.getStatus(),
                notification.getCreatedAt()
        );
    }
}
