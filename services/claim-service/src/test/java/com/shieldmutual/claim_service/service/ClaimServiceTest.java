package com.shieldmutual.claim_service.service;

import com.shieldmutual.claim_service.dto.ClaimRequest;
import com.shieldmutual.claim_service.dto.ClaimResponse;
import com.shieldmutual.claim_service.dto.ClaimStatusUpdateRequest;
import com.shieldmutual.claim_service.entity.Claim;
import com.shieldmutual.claim_service.exception.DuplicateResourceException;
import com.shieldmutual.claim_service.exception.InvalidClaimStatusException;
import com.shieldmutual.claim_service.exception.ResourceNotFoundException;
import com.shieldmutual.claim_service.repository.ClaimRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    @Mock
    private ClaimRepository claimRepository;

    @InjectMocks
    private ClaimService claimService;

    private UUID sampleId;
    private Claim sampleClaim;

    @BeforeEach
    void setUp() {
        sampleId = UUID.randomUUID();
        sampleClaim = new Claim();
        sampleClaim.setId(sampleId);
        sampleClaim.setClaimNumber("CLM-20261201-ABCD1234");
        sampleClaim.setPolicyNumber("POL-10001");
        sampleClaim.setCustomerName("Kasun Perera");
        sampleClaim.setDescription("Rear bumper collision damage at traffic light");
        sampleClaim.setIncidentDate(LocalDate.of(2026, 12, 1));
        sampleClaim.setClaimAmount(new BigDecimal("125000.50"));
        sampleClaim.setStatus("SUBMITTED");
        sampleClaim.setCreatedAt(LocalDateTime.now().minusHours(1));
        sampleClaim.setUpdatedAt(LocalDateTime.now().minusHours(1));
    }

    @Test
    void createClaim_generatesClaimNumberAndSetsSubmittedStatus() {
        ClaimRequest request = buildValidRequest();
        when(claimRepository.existsByClaimNumberIgnoreCase(anyString())).thenReturn(false);
        when(claimRepository.save(any(Claim.class))).thenAnswer(invocation -> {
            Claim toSave = invocation.getArgument(0);
            toSave.setId(sampleId);
            toSave.setCreatedAt(LocalDateTime.now());
            toSave.setUpdatedAt(LocalDateTime.now());
            return toSave;
        });

        ClaimResponse response = claimService.createClaim(request);

        assertEquals(sampleId, response.id());
        assertNotNull(response.claimNumber());
        assertTrue(response.claimNumber().startsWith("CLM-"));
        assertEquals("SUBMITTED", response.status());
        assertEquals("POL-10001", response.policyNumber());
        verify(claimRepository, times(1)).save(any(Claim.class));
    }

    @Test
    void createClaim_withDuplicateClaimNumber_throwsDuplicateResourceException() {
        ClaimRequest request = buildValidRequest();
        request.setClaimNumber("CLM-20261201-ABCD1234");
        when(claimRepository.existsByClaimNumberIgnoreCase("CLM-20261201-ABCD1234")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> claimService.createClaim(request));
        verify(claimRepository, never()).save(any(Claim.class));
    }

    @Test
    void getAllClaims_returnsOrderedClaims() {
        when(claimRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(sampleClaim));

        List<ClaimResponse> claims = claimService.getAllClaims();

        assertEquals(1, claims.size());
        assertEquals("CLM-20261201-ABCD1234", claims.get(0).claimNumber());
    }

    @Test
    void getClaimById_whenFound_returnsClaim() {
        when(claimRepository.findById(sampleId)).thenReturn(Optional.of(sampleClaim));

        ClaimResponse response = claimService.getClaimById(sampleId);

        assertEquals(sampleId, response.id());
        assertEquals("Kasun Perera", response.customerName());
    }

    @Test
    void getClaimById_whenMissing_throwsResourceNotFound() {
        when(claimRepository.findById(sampleId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> claimService.getClaimById(sampleId));
    }

    @Test
    void getClaimByNumber_whenFound_returnsClaim() {
        when(claimRepository.findByClaimNumberIgnoreCase("CLM-20261201-ABCD1234"))
                .thenReturn(Optional.of(sampleClaim));

        ClaimResponse response = claimService.getClaimByNumber("CLM-20261201-ABCD1234");

        assertEquals(sampleId, response.id());
        assertEquals("CLM-20261201-ABCD1234", response.claimNumber());
    }

    @Test
    void getClaimByNumber_whenMissing_throwsResourceNotFound() {
        when(claimRepository.findByClaimNumberIgnoreCase("CLM-UNKNOWN")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> claimService.getClaimByNumber("CLM-UNKNOWN"));
    }

    @Test
    void updateClaim_updatesFieldsAndSaves() {
        ClaimRequest request = buildValidRequest();
        request.setCustomerName("Nimal Silva");
        request.setClaimAmount(new BigDecimal("175000.00"));
        request.setStatus("UNDER_REVIEW");

        when(claimRepository.findById(sampleId)).thenReturn(Optional.of(sampleClaim));
        when(claimRepository.save(any(Claim.class))).thenAnswer(inv -> inv.getArgument(0));

        ClaimResponse response = claimService.updateClaim(sampleId, request);

        assertEquals("Nimal Silva", response.customerName());
        assertEquals(new BigDecimal("175000.00"), response.claimAmount());
        assertEquals("UNDER_REVIEW", response.status());
        verify(claimRepository).save(sampleClaim);
    }

    @Test
    void updateClaimStatus_whenValidStatus_updatesStatus() {
        when(claimRepository.findById(sampleId)).thenReturn(Optional.of(sampleClaim));
        when(claimRepository.save(any(Claim.class))).thenAnswer(inv -> inv.getArgument(0));

        ClaimResponse response = claimService.updateClaimStatus(
                sampleId,
                new ClaimStatusUpdateRequest("approved")
        );

        assertEquals("APPROVED", response.status());
        verify(claimRepository).save(sampleClaim);
    }

    @Test
    void updateClaimStatus_whenInvalidStatus_throwsInvalidClaimStatusException() {
        assertThrows(
                InvalidClaimStatusException.class,
                () -> claimService.updateClaimStatus(sampleId, new ClaimStatusUpdateRequest("INVALID_STATE"))
        );
        verify(claimRepository, never()).save(any(Claim.class));
    }

    @Test
    void deleteClaim_whenFound_deletesClaim() {
        when(claimRepository.findById(sampleId)).thenReturn(Optional.of(sampleClaim));

        claimService.deleteClaim(sampleId);

        verify(claimRepository).delete(sampleClaim);
    }

    @Test
    void deleteClaim_whenMissing_throwsResourceNotFound() {
        when(claimRepository.findById(sampleId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> claimService.deleteClaim(sampleId));
    }

    private ClaimRequest buildValidRequest() {
        ClaimRequest request = new ClaimRequest();
        request.setPolicyNumber("POL-10001");
        request.setCustomerName("Kasun Perera");
        request.setDescription("Rear bumper collision damage at traffic light");
        request.setIncidentDate(LocalDate.of(2026, 12, 1));
        request.setClaimAmount(new BigDecimal("125000.50"));
        return request;
    }
}
