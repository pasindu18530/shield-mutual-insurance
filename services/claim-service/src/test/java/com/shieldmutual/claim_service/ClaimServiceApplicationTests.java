package com.shieldmutual.claim_service;

import com.shieldmutual.claim_service.controller.ClaimController;
import com.shieldmutual.claim_service.controller.HealthController;
import com.shieldmutual.claim_service.dto.ClaimRequest;
import com.shieldmutual.claim_service.dto.ClaimResponse;
import com.shieldmutual.claim_service.dto.ClaimStatusUpdateRequest;
import com.shieldmutual.claim_service.exception.DuplicateResourceException;
import com.shieldmutual.claim_service.exception.InvalidClaimStatusException;
import com.shieldmutual.claim_service.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class ClaimServiceApplicationTests {

    @Autowired
    private HealthController healthController;

    @Autowired
    private ClaimController claimController;

    @Test
    void contextLoadsAndHealthReturnsUp() {
        ResponseEntity<Map<String, String>> health = healthController.healthCheck();
        assertEquals(HttpStatus.OK, health.getStatusCode());
        assertNotNull(health.getBody());
        assertEquals("claim-service", health.getBody().get("service"));
        assertEquals("UP", health.getBody().get("status"));
    }

    @Test
    void fullClaimCrudLifecyclePersistsAndValidatesCorrectly() {
        ClaimRequest createReq = new ClaimRequest();
        createReq.setPolicyNumber("POL-9001");
        createReq.setCustomerName("Amaya Fernando");
        createReq.setDescription("Side mirror and door scratch in parking lot");
        createReq.setIncidentDate(LocalDate.now().minusDays(2));
        createReq.setClaimAmount(new BigDecimal("68000.00"));

        ResponseEntity<ClaimResponse> createRes = claimController.createClaim(createReq);
        assertEquals(HttpStatus.CREATED, createRes.getStatusCode());
        ClaimResponse created = createRes.getBody();
        assertNotNull(created);
        assertNotNull(created.id());
        assertTrue(created.claimNumber().startsWith("CLM-"));
        assertEquals("SUBMITTED", created.status());
        assertNotNull(created.createdAt());
        assertNotNull(created.updatedAt());

        ResponseEntity<List<ClaimResponse>> allRes = claimController.getAllClaims();
        assertEquals(HttpStatus.OK, allRes.getStatusCode());
        assertNotNull(allRes.getBody());
        assertEquals(1, allRes.getBody().size());

        ResponseEntity<ClaimResponse> byIdRes = claimController.getClaimById(created.id());
        assertEquals(HttpStatus.OK, byIdRes.getStatusCode());
        assertEquals(created.claimNumber(), byIdRes.getBody().claimNumber());

        ResponseEntity<ClaimResponse> byNumberRes = claimController.getClaimByNumber(created.claimNumber());
        assertEquals(HttpStatus.OK, byNumberRes.getStatusCode());
        assertEquals(created.id(), byNumberRes.getBody().id());

        ClaimRequest duplicateReq = new ClaimRequest();
        duplicateReq.setClaimNumber(created.claimNumber());
        duplicateReq.setPolicyNumber("POL-9002");
        duplicateReq.setCustomerName("Duplicate Test");
        duplicateReq.setDescription("Duplicate claim number test");
        duplicateReq.setIncidentDate(LocalDate.now().minusDays(1));
        duplicateReq.setClaimAmount(new BigDecimal("15000.00"));
        assertThrows(DuplicateResourceException.class, () -> claimController.createClaim(duplicateReq));

        ClaimRequest updateReq = new ClaimRequest();
        updateReq.setPolicyNumber("POL-9001");
        updateReq.setCustomerName("Amaya Fernando");
        updateReq.setDescription("Side mirror replacement and door repaint");
        updateReq.setIncidentDate(LocalDate.now().minusDays(2));
        updateReq.setClaimAmount(new BigDecimal("82500.00"));
        ResponseEntity<ClaimResponse> updatedRes = claimController.updateClaim(created.id(), updateReq);
        assertEquals(HttpStatus.OK, updatedRes.getStatusCode());
        assertEquals(new BigDecimal("82500.00"), updatedRes.getBody().claimAmount());

        ResponseEntity<ClaimResponse> statusRes = claimController.updateClaimStatus(
                created.id(),
                new ClaimStatusUpdateRequest("UNDER_REVIEW")
        );
        assertEquals(HttpStatus.OK, statusRes.getStatusCode());
        assertEquals("UNDER_REVIEW", statusRes.getBody().status());

        assertThrows(
                InvalidClaimStatusException.class,
                () -> claimController.updateClaimStatus(created.id(), new ClaimStatusUpdateRequest("PENDING"))
        );

        ResponseEntity<Map<String, String>> deleteRes = claimController.deleteClaim(created.id());
        assertEquals(HttpStatus.OK, deleteRes.getStatusCode());

        assertThrows(ResourceNotFoundException.class, () -> claimController.getClaimById(created.id()));
    }
}
