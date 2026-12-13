package com.shieldmutual.claim_service.controller;

import com.shieldmutual.claim_service.dto.ClaimResponse;
import com.shieldmutual.claim_service.exception.DuplicateResourceException;
import com.shieldmutual.claim_service.exception.GlobalExceptionHandler;
import com.shieldmutual.claim_service.exception.InvalidClaimStatusException;
import com.shieldmutual.claim_service.exception.ResourceNotFoundException;
import com.shieldmutual.claim_service.service.ClaimService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({ClaimController.class, HealthController.class})
@Import(GlobalExceptionHandler.class)
class ClaimControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClaimService claimService;

    @Test
    void healthEndpoint_returnsServiceAndStatusUp() throws Exception {
        mockMvc.perform(get("/api/claims/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("claim-service"))
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void createClaim_whenValid_returns201Created() throws Exception {
        UUID id = UUID.randomUUID();
        ClaimResponse response = sampleResponse(id, "CLM-20261201-ABCD1234", "SUBMITTED");
        when(claimService.createClaim(any())).thenReturn(response);

        String payload = """
                {
                  "policyNumber": "POL-10001",
                  "customerName": "Kasun Perera",
                  "description": "Front fender dent from minor accident",
                  "incidentDate": "2026-12-01",
                  "claimAmount": 95000.00
                }
                """;

        mockMvc.perform(post("/api/claims")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.claimNumber").value("CLM-20261201-ABCD1234"))
                .andExpect(jsonPath("$.status").value("SUBMITTED"));
    }

    @Test
    void createClaim_whenInvalidInput_returns400BadRequest() throws Exception {
        String futureDate = LocalDate.now().plusDays(10).toString();
        String payload = """
                {
                  "policyNumber": "",
                  "customerName": "",
                  "description": "",
                  "incidentDate": "%s",
                  "claimAmount": -50.00
                }
                """.formatted(futureDate);

        mockMvc.perform(post("/api/claims")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.details.policyNumber").exists())
                .andExpect(jsonPath("$.details.customerName").exists())
                .andExpect(jsonPath("$.details.description").exists())
                .andExpect(jsonPath("$.details.incidentDate").exists())
                .andExpect(jsonPath("$.details.claimAmount").exists());
    }

    @Test
    void createClaim_whenDuplicateClaimNumber_returns409Conflict() throws Exception {
        when(claimService.createClaim(any())).thenThrow(
                new DuplicateResourceException("Claim with claim number 'CLM-DUP-01' already exists")
        );

        String payload = """
                {
                  "claimNumber": "CLM-DUP-01",
                  "policyNumber": "POL-10001",
                  "customerName": "Kasun Perera",
                  "description": "Windshield crack",
                  "incidentDate": "2026-12-01",
                  "claimAmount": 45000.00
                }
                """;

        mockMvc.perform(post("/api/claims")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void getAllClaims_returns200AndList() throws Exception {
        UUID id = UUID.randomUUID();
        when(claimService.getAllClaims()).thenReturn(
                List.of(sampleResponse(id, "CLM-20261201-ABCD1234", "SUBMITTED"))
        );

        mockMvc.perform(get("/api/claims"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id.toString()))
                .andExpect(jsonPath("$[0].policyNumber").value("POL-10001"));
    }

    @Test
    void getClaimById_whenFound_returns200() throws Exception {
        UUID id = UUID.randomUUID();
        when(claimService.getClaimById(id)).thenReturn(
                sampleResponse(id, "CLM-20261201-ABCD1234", "SUBMITTED")
        );

        mockMvc.perform(get("/api/claims/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    void getClaimById_whenNotFound_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(claimService.getClaimById(id)).thenThrow(new ResourceNotFoundException(id));

        mockMvc.perform(get("/api/claims/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getClaimByNumber_whenFound_returns200() throws Exception {
        UUID id = UUID.randomUUID();
        when(claimService.getClaimByNumber("CLM-20261201-ABCD1234")).thenReturn(
                sampleResponse(id, "CLM-20261201-ABCD1234", "SUBMITTED")
        );

        mockMvc.perform(get("/api/claims/number/{claimNumber}", "CLM-20261201-ABCD1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.claimNumber").value("CLM-20261201-ABCD1234"));
    }

    @Test
    void updateClaim_whenValid_returns200() throws Exception {
        UUID id = UUID.randomUUID();
        when(claimService.updateClaim(eq(id), any())).thenReturn(
                sampleResponse(id, "CLM-20261201-ABCD1234", "UNDER_REVIEW")
        );

        String payload = """
                {
                  "policyNumber": "POL-10001",
                  "customerName": "Kasun Perera",
                  "description": "Updated repair estimate after inspection",
                  "incidentDate": "2026-12-01",
                  "claimAmount": 110000.00
                }
                """;

        mockMvc.perform(put("/api/claims/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"));
    }

    @Test
    void updateClaimStatus_whenValid_returns200() throws Exception {
        UUID id = UUID.randomUUID();
        when(claimService.updateClaimStatus(eq(id), any())).thenReturn(
                sampleResponse(id, "CLM-20261201-ABCD1234", "APPROVED")
        );

        mockMvc.perform(patch("/api/claims/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"APPROVED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void updateClaimStatus_whenInvalidStatus_returns400() throws Exception {
        UUID id = UUID.randomUUID();
        when(claimService.updateClaimStatus(eq(id), any())).thenThrow(
                new InvalidClaimStatusException("Invalid claim status 'UNKNOWN'")
        );

        mockMvc.perform(patch("/api/claims/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"UNKNOWN\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void deleteClaim_whenFound_returns200() throws Exception {
        UUID id = UUID.randomUUID();
        doNothing().when(claimService).deleteClaim(id);

        mockMvc.perform(delete("/api/claims/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Claim deleted successfully"))
                .andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    void deleteClaim_whenMissing_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ResourceNotFoundException(id)).when(claimService).deleteClaim(id);

        mockMvc.perform(delete("/api/claims/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    private ClaimResponse sampleResponse(UUID id, String claimNumber, String status) {
        LocalDateTime now = LocalDateTime.now();
        return new ClaimResponse(
                id,
                claimNumber,
                "POL-10001",
                "Kasun Perera",
                "Front fender dent from minor accident",
                LocalDate.of(2026, 12, 1),
                new BigDecimal("95000.00"),
                status,
                now,
                now
        );
    }
}
