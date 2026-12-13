package com.shieldmutual.claim_service.dto;

import com.shieldmutual.claim_service.entity.Claim;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ClaimResponse(
        UUID id,
        String claimNumber,
        String policyNumber,
        String customerName,
        String description,
        LocalDate incidentDate,
        BigDecimal claimAmount,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ClaimResponse fromEntity(Claim claim) {
        return new ClaimResponse(
                claim.getId(),
                claim.getClaimNumber(),
                claim.getPolicyNumber(),
                claim.getCustomerName(),
                claim.getDescription(),
                claim.getIncidentDate(),
                claim.getClaimAmount(),
                claim.getStatus(),
                claim.getCreatedAt(),
                claim.getUpdatedAt()
        );
    }
}
