package com.shieldmutual.notification_service.service;

import com.shieldmutual.notification_service.dto.CreateNotificationRequest;
import com.shieldmutual.notification_service.dto.NotificationResponse;
import com.shieldmutual.notification_service.dto.UpdateNotificationStatusRequest;
import com.shieldmutual.notification_service.entity.Notification;
import com.shieldmutual.notification_service.exception.NotificationNotFoundException;
import com.shieldmutual.notification_service.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    private Notification sampleNotification;
    private UUID sampleId;

    @BeforeEach
    void setUp() {
        sampleId = UUID.randomUUID();
        sampleNotification = new Notification();
        sampleNotification.setId(sampleId);
        sampleNotification.setClaimId("CLM-1001");
        sampleNotification.setRecipient("customer@example.com");
        sampleNotification.setMessage("Your claim has been received.");
        sampleNotification.setNotificationType("EMAIL");
        sampleNotification.setStatus("PENDING");
        sampleNotification.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void createNotification_savesAndReturnsResponse() {
        CreateNotificationRequest request = new CreateNotificationRequest();
        request.setClaimId("CLM-1001");
        request.setRecipient("customer@example.com");
        request.setMessage("Your claim has been received.");
        request.setNotificationType("email");

        when(notificationRepository.save(any(Notification.class))).thenReturn(sampleNotification);

        NotificationResponse response = notificationService.createNotification(request);

        assertEquals(sampleId, response.id());
        assertEquals("CLM-1001", response.claimId());
        assertEquals("EMAIL", response.notificationType());
        verify(notificationRepository, times(1)).save(any(Notification.class));
    }

    @Test
    void getAllNotifications_returnsList() {
        when(notificationRepository.findAllByOrderByCreatedAtDesc())
                .thenReturn(List.of(sampleNotification));

        List<NotificationResponse> responses = notificationService.getAllNotifications();

        assertEquals(1, responses.size());
        assertEquals("CLM-1001", responses.get(0).claimId());
    }

    @Test
    void getNotificationById_whenFound_returnsResponse() {
        when(notificationRepository.findById(sampleId)).thenReturn(Optional.of(sampleNotification));

        NotificationResponse response = notificationService.getNotificationById(sampleId);

        assertEquals(sampleId, response.id());
    }

    @Test
    void getNotificationById_whenMissing_throwsNotFound() {
        when(notificationRepository.findById(sampleId)).thenReturn(Optional.empty());

        assertThrows(NotificationNotFoundException.class,
                () -> notificationService.getNotificationById(sampleId));
    }

    @Test
    void getNotificationsByClaimId_returnsMatchingList() {
        when(notificationRepository.findByClaimIdOrderByCreatedAtDesc("CLM-1001"))
                .thenReturn(List.of(sampleNotification));

        List<NotificationResponse> responses = notificationService.getNotificationsByClaimId("CLM-1001");

        assertEquals(1, responses.size());
        assertEquals("CLM-1001", responses.get(0).claimId());
    }

    @Test
    void updateNotificationStatus_updatesAndSaves() {
        UpdateNotificationStatusRequest request = new UpdateNotificationStatusRequest();
        request.setStatus("sent");

        when(notificationRepository.findById(sampleId)).thenReturn(Optional.of(sampleNotification));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        NotificationResponse response = notificationService.updateNotificationStatus(sampleId, request);

        assertEquals("SENT", response.status());
        verify(notificationRepository).save(sampleNotification);
    }

    @Test
    void deleteNotification_whenFound_deletesEntity() {
        when(notificationRepository.findById(sampleId)).thenReturn(Optional.of(sampleNotification));

        notificationService.deleteNotification(sampleId);

        verify(notificationRepository).delete(sampleNotification);
    }

    @Test
    void deleteNotification_whenMissing_throwsNotFound() {
        when(notificationRepository.findById(sampleId)).thenReturn(Optional.empty());

        assertThrows(NotificationNotFoundException.class,
                () -> notificationService.deleteNotification(sampleId));
    }
}
