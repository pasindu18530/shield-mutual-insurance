package com.shieldmutual.claim_service.service;

import com.shieldmutual.claim_service.client.PolicyLookupClient;
import com.shieldmutual.claim_service.dto.ClaimRequest;
import com.shieldmutual.claim_service.dto.ClaimResponse;
import com.shieldmutual.claim_service.dto.ClaimStatusUpdateRequest;
import com.shieldmutual.claim_service.entity.Claim;
import com.shieldmutual.claim_service.entity.ClaimStatus;
import com.shieldmutual.claim_service.exception.DuplicateResourceException;
import com.shieldmutual.claim_service.exception.ResourceNotFoundException;
import com.shieldmutual.claim_service.repository.ClaimRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class ClaimService {

    private static final DateTimeFormatter CLAIM_DATE_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;

    private final ClaimRepository claimRepository;
    private final PolicyLookupClient policyLookupClient;

    public ClaimService(ClaimRepository claimRepository) {
        this(claimRepository, null);
    }

    @Autowired
    public ClaimService(ClaimRepository claimRepository, PolicyLookupClient policyLookupClient) {
        this.claimRepository = claimRepository;
        this.policyLookupClient = policyLookupClient;
    }

    public ClaimResponse createClaim(ClaimRequest request) {
        String policyNumber = request.getPolicyNumber().trim();
        if (policyLookupClient != null) {
            policyLookupClient.verifyPolicyExists(policyNumber);
        }

        String claimNumber = resolveClaimNumberForCreation(request.getClaimNumber());

        Claim claim = new Claim();
        claim.setClaimNumber(claimNumber);
        claim.setPolicyNumber(policyNumber);
        claim.setCustomerName(request.getCustomerName().trim());
        claim.setDescription(request.getDescription().trim());
        claim.setIncidentDate(request.getIncidentDate());
        claim.setClaimAmount(request.getClaimAmount());
        claim.setStatus(ClaimStatus.SUBMITTED.name());

        Claim saved = claimRepository.save(claim);
        return ClaimResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<ClaimResponse> getAllClaims() {
        return claimRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(ClaimResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClaimResponse getClaimById(UUID id) {
        return ClaimResponse.fromEntity(findClaimOrThrow(id));
    }

    @Transactional(readOnly = true)
    public ClaimResponse getClaimByNumber(String claimNumber) {
        String normalized = claimNumber == null ? "" : claimNumber.trim();
        Claim claim = claimRepository.findByClaimNumberIgnoreCase(normalized)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Claim not found with claim number: " + normalized
                ));
        return ClaimResponse.fromEntity(claim);
    }

    public ClaimResponse updateClaim(UUID id, ClaimRequest request) {
        Claim existing = findClaimOrThrow(id);

        if (request.getClaimNumber() != null && !request.getClaimNumber().isBlank()) {
            String requestedNumber = request.getClaimNumber().trim().toUpperCase(Locale.ROOT);
            if (!existing.getClaimNumber().equalsIgnoreCase(requestedNumber)
                    && claimRepository.existsByClaimNumberIgnoreCase(requestedNumber)) {
                throw new DuplicateResourceException(
                        "Claim with claim number '" + requestedNumber + "' already exists"
                );
            }
            existing.setClaimNumber(requestedNumber);
        }

        existing.setPolicyNumber(request.getPolicyNumber().trim());
        existing.setCustomerName(request.getCustomerName().trim());
        existing.setDescription(request.getDescription().trim());
        existing.setIncidentDate(request.getIncidentDate());
        existing.setClaimAmount(request.getClaimAmount());

        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            existing.setStatus(ClaimStatus.normalizeAndValidate(request.getStatus()));
        }

        existing.setUpdatedAt(LocalDateTime.now());
        Claim updated = claimRepository.save(existing);
        return ClaimResponse.fromEntity(updated);
    }

    public ClaimResponse updateClaimStatus(UUID id, ClaimStatusUpdateRequest request) {
        String normalizedStatus = ClaimStatus.normalizeAndValidate(request.getStatus());
        Claim existing = findClaimOrThrow(id);
        existing.setStatus(normalizedStatus);
        existing.setUpdatedAt(LocalDateTime.now());
        Claim updated = claimRepository.save(existing);
        return ClaimResponse.fromEntity(updated);
    }

    public void deleteClaim(UUID id) {
        Claim existing = findClaimOrThrow(id);
        claimRepository.delete(existing);
    }

    private Claim findClaimOrThrow(UUID id) {
        return claimRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(id));
    }

    private String resolveClaimNumberForCreation(String requestedClaimNumber) {
        if (requestedClaimNumber != null && !requestedClaimNumber.isBlank()) {
            String candidate = requestedClaimNumber.trim().toUpperCase(Locale.ROOT);
            if (claimRepository.existsByClaimNumberIgnoreCase(candidate)) {
                throw new DuplicateResourceException(
                        "Claim with claim number '" + candidate + "' already exists"
                );
            }
            return candidate;
        }
        return generateUniqueClaimNumber();
    }

    private String generateUniqueClaimNumber() {
        String datePart = LocalDate.now().format(CLAIM_DATE_FORMAT);
        String candidate;
        do {
            String randomPart = UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 8)
                    .toUpperCase(Locale.ROOT);
            candidate = "CLM-" + datePart + "-" + randomPart;
        } while (claimRepository.existsByClaimNumberIgnoreCase(candidate));
        return candidate;
    }
}
