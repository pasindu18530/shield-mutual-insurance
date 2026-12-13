package com.shieldmutual.notification_service.controller;

import com.shieldmutual.notification_service.dto.CreateNotificationRequest;
import com.shieldmutual.notification_service.dto.NotificationResponse;
import com.shieldmutual.notification_service.dto.UpdateNotificationStatusRequest;
import com.shieldmutual.notification_service.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "service", "Notification Management Service",
                "status", "UP",
                "message", "Notification Service is running successfully"
        ));
    }

    @PostMapping
    public ResponseEntity<NotificationResponse> createNotification(
            @Valid @RequestBody CreateNotificationRequest request) {
        NotificationResponse response = notificationService.createNotification(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getAllNotifications() {
        return ResponseEntity.ok(notificationService.getAllNotifications());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getNotificationById(@PathVariable UUID id) {
        return ResponseEntity.ok(notificationService.getNotificationById(id));
    }

    @GetMapping("/claim/{claimId}")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByClaimId(
            @PathVariable String claimId) {
        return ResponseEntity.ok(notificationService.getNotificationsByClaimId(claimId));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<NotificationResponse> updateNotificationStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateNotificationStatusRequest request) {
        return ResponseEntity.ok(notificationService.updateNotificationStatus(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteNotification(@PathVariable UUID id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.ok(Map.of(
                "message", "Notification deleted successfully",
                "id", id.toString()
        ));
    }
}
