package com.shieldmutual.notification_service.service;

import com.shieldmutual.notification_service.client.ClaimLookupClient;
import com.shieldmutual.notification_service.dto.CreateNotificationRequest;
import com.shieldmutual.notification_service.dto.NotificationResponse;
import com.shieldmutual.notification_service.dto.UpdateNotificationStatusRequest;
import com.shieldmutual.notification_service.entity.Notification;
import com.shieldmutual.notification_service.exception.NotificationNotFoundException;
import com.shieldmutual.notification_service.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final ClaimLookupClient claimLookupClient;

    public NotificationService(NotificationRepository notificationRepository) {
        this(notificationRepository, null);
    }

    @Autowired
    public NotificationService(NotificationRepository notificationRepository, ClaimLookupClient claimLookupClient) {
        this.notificationRepository = notificationRepository;
        this.claimLookupClient = claimLookupClient;
    }

    public NotificationResponse createNotification(CreateNotificationRequest request) {
        String claimId = request.getClaimId().trim();
        if (claimLookupClient != null) {
            claimLookupClient.verifyClaimExists(claimId);
        }

        Notification notification = new Notification();
        notification.setClaimId(claimId);
        notification.setRecipient(request.getRecipient().trim());
        notification.setMessage(request.getMessage().trim());
        notification.setNotificationType(request.getNotificationType().trim().toUpperCase());

        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            notification.setStatus(request.getStatus().trim().toUpperCase());
        }

        Notification saved = notificationRepository.save(notification);
        return NotificationResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getAllNotifications() {
        return notificationRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(NotificationResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public NotificationResponse getNotificationById(UUID id) {
        Notification notification = findNotificationOrThrow(id);
        return NotificationResponse.fromEntity(notification);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsByClaimId(String claimId) {
        return notificationRepository.findByClaimIdOrderByCreatedAtDesc(claimId.trim())
                .stream()
                .map(NotificationResponse::fromEntity)
                .toList();
    }

    public NotificationResponse updateNotificationStatus(UUID id, UpdateNotificationStatusRequest request) {
        Notification notification = findNotificationOrThrow(id);
        notification.setStatus(request.getStatus().trim().toUpperCase());
        Notification updated = notificationRepository.save(notification);
        return NotificationResponse.fromEntity(updated);
    }

    public void deleteNotification(UUID id) {
        Notification notification = findNotificationOrThrow(id);
        notificationRepository.delete(notification);
    }

    private Notification findNotificationOrThrow(UUID id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new NotificationNotFoundException(id));
    }
}
