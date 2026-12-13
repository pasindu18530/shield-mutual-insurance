package com.shieldmutual.notification_service.controller;

import com.shieldmutual.notification_service.dto.NotificationResponse;
import com.shieldmutual.notification_service.exception.NotificationNotFoundException;
import com.shieldmutual.notification_service.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationService notificationService;

    @Test
    void healthEndpoint_returnsUp() throws Exception {
        mockMvc.perform(get("/api/notifications/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("Notification Management Service"));
    }

    @Test
    void createNotification_whenValid_returnsCreated() throws Exception {
        UUID id = UUID.randomUUID();
        NotificationResponse response = new NotificationResponse(
                id, "CLM-1001", "user@example.com", "Claim approved", "EMAIL", "PENDING", LocalDateTime.now()
        );
        when(notificationService.createNotification(any())).thenReturn(response);

        String body = """
                {
                  "claimId": "CLM-1001",
                  "recipient": "user@example.com",
                  "message": "Claim approved",
                  "notificationType": "EMAIL"
                }
                """;

        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void createNotification_whenInvalid_returnsBadRequest() throws Exception {
        String body = """
                {
                  "claimId": "",
                  "recipient": "",
                  "message": "",
                  "notificationType": ""
                }
                """;

        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.details.claimId").exists());
    }

    @Test
    void getAllNotifications_returnsList() throws Exception {
        UUID id = UUID.randomUUID();
        NotificationResponse response = new NotificationResponse(
                id, "CLM-1001", "user@example.com", "Claim approved", "EMAIL", "PENDING", LocalDateTime.now()
        );
        when(notificationService.getAllNotifications()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].claimId").value("CLM-1001"));
    }

    @Test
    void getNotificationById_whenNotFound_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(notificationService.getNotificationById(id)).thenThrow(new NotificationNotFoundException(id));

        mockMvc.perform(get("/api/notifications/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getNotificationsByClaimId_returnsList() throws Exception {
        UUID id = UUID.randomUUID();
        NotificationResponse response = new NotificationResponse(
                id, "CLM-1001", "user@example.com", "Claim approved", "EMAIL", "PENDING", LocalDateTime.now()
        );
        when(notificationService.getNotificationsByClaimId("CLM-1001")).thenReturn(List.of(response));

        mockMvc.perform(get("/api/notifications/claim/CLM-1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id.toString()));
    }

    @Test
    void updateNotificationStatus_returnsUpdated() throws Exception {
        UUID id = UUID.randomUUID();
        NotificationResponse response = new NotificationResponse(
                id, "CLM-1001", "user@example.com", "Claim approved", "EMAIL", "SENT", LocalDateTime.now()
        );
        when(notificationService.updateNotificationStatus(eq(id), any())).thenReturn(response);

        mockMvc.perform(patch("/api/notifications/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"SENT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SENT"));
    }

    @Test
    void deleteNotification_returnsOk() throws Exception {
        UUID id = UUID.randomUUID();
        doNothing().when(notificationService).deleteNotification(id);

        mockMvc.perform(delete("/api/notifications/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Notification deleted successfully"))
                .andExpect(jsonPath("$.id").value(id.toString()));
    }
}
