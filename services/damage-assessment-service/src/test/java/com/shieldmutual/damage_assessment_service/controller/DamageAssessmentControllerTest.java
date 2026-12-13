package com.shieldmutual.damage_assessment_service.controller;

import com.shieldmutual.damage_assessment_service.dto.DamageAssessmentResponse;
import com.shieldmutual.damage_assessment_service.exception.AssessmentNotFoundException;
import com.shieldmutual.damage_assessment_service.service.DamageAssessmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DamageAssessmentController.class)
class DamageAssessmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DamageAssessmentService assessmentService;

    @Test
    void healthEndpoint_returnsUp() throws Exception {
        mockMvc.perform(get("/api/assessments/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void createAssessment_whenValid_returnsCreated() throws Exception {
        UUID id = UUID.randomUUID();
        DamageAssessmentResponse response = new DamageAssessmentResponse(
                id, "CLM-2026-001", "IMG-1001", "Front bumper dent", "MODERATE",
                new BigDecimal("125000.00"), "PENDING", LocalDateTime.now()
        );
        when(assessmentService.createAssessment(any())).thenReturn(response);

        String body = """
                {
                  "claimId": "CLM-2026-001",
                  "imageId": "IMG-1001",
                  "damageDescription": "Front bumper dent",
                  "damageSeverity": "MODERATE",
                  "estimatedCost": 125000.00
                }
                """;

        mockMvc.perform(post("/api/assessments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.assessmentStatus").value("PENDING"));
    }

    @Test
    void createAssessment_whenInvalid_returnsBadRequest() throws Exception {
        String body = """
                {
                  "claimId": "",
                  "imageId": "",
                  "damageDescription": "",
                  "damageSeverity": ""
                }
                """;

        mockMvc.perform(post("/api/assessments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void getAllAssessments_returnsList() throws Exception {
        UUID id = UUID.randomUUID();
        DamageAssessmentResponse response = new DamageAssessmentResponse(
                id, "CLM-2026-001", "IMG-1001", "Front bumper dent", "MODERATE",
                new BigDecimal("125000.00"), "PENDING", LocalDateTime.now()
        );
        when(assessmentService.getAllAssessments()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/assessments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].claimId").value("CLM-2026-001"));
    }

    @Test
    void getAssessmentById_whenNotFound_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(assessmentService.getAssessmentById(id)).thenThrow(new AssessmentNotFoundException(id));

        mockMvc.perform(get("/api/assessments/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void updateAssessment_returnsUpdated() throws Exception {
        UUID id = UUID.randomUUID();
        DamageAssessmentResponse response = new DamageAssessmentResponse(
                id, "CLM-2026-001", "IMG-1001", "Updated", "HIGH",
                new BigDecimal("200000.00"), "COMPLETED", LocalDateTime.now()
        );
        when(assessmentService.updateAssessment(eq(id), any())).thenReturn(response);

        String body = """
                {
                  "claimId": "CLM-2026-001",
                  "imageId": "IMG-1001",
                  "damageDescription": "Updated",
                  "damageSeverity": "HIGH",
                  "estimatedCost": 200000.00,
                  "assessmentStatus": "COMPLETED"
                }
                """;

        mockMvc.perform(put("/api/assessments/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.damageSeverity").value("HIGH"));
    }

    @Test
    void updateAssessmentStatus_returnsUpdated() throws Exception {
        UUID id = UUID.randomUUID();
        DamageAssessmentResponse response = new DamageAssessmentResponse(
                id, "CLM-2026-001", "IMG-1001", "Front bumper dent", "MODERATE",
                new BigDecimal("125000.00"), "APPROVED", LocalDateTime.now()
        );
        when(assessmentService.updateAssessmentStatus(eq(id), any())).thenReturn(response);

        mockMvc.perform(patch("/api/assessments/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"assessmentStatus\": \"APPROVED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assessmentStatus").value("APPROVED"));
    }

    @Test
    void deleteAssessment_returnsOk() throws Exception {
        UUID id = UUID.randomUUID();
        doNothing().when(assessmentService).deleteAssessment(id);

        mockMvc.perform(delete("/api/assessments/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Damage assessment deleted successfully"));
    }
}
