package com.shieldmutual.claim_service.controller;

import com.shieldmutual.claim_service.dto.ClaimRequest;
import com.shieldmutual.claim_service.dto.ClaimResponse;
import com.shieldmutual.claim_service.dto.ClaimStatusUpdateRequest;
import com.shieldmutual.claim_service.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    public ResponseEntity<ClaimResponse> createClaim(@Valid @RequestBody ClaimRequest request) {
        ClaimResponse created = claimService.createClaim(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<ClaimResponse>> getAllClaims() {
        return ResponseEntity.ok(claimService.getAllClaims());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClaimResponse> getClaimById(@PathVariable UUID id) {
        return ResponseEntity.ok(claimService.getClaimById(id));
    }

    @GetMapping("/number/{claimNumber}")
    public ResponseEntity<ClaimResponse> getClaimByNumber(@PathVariable String claimNumber) {
        return ResponseEntity.ok(claimService.getClaimByNumber(claimNumber));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClaimResponse> updateClaim(
            @PathVariable UUID id,
            @Valid @RequestBody ClaimRequest request) {
        return ResponseEntity.ok(claimService.updateClaim(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ClaimResponse> updateClaimStatus(
            @PathVariable UUID id,
            @Valid @RequestBody ClaimStatusUpdateRequest request) {
        return ResponseEntity.ok(claimService.updateClaimStatus(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteClaim(@PathVariable UUID id) {
        claimService.deleteClaim(id);
        Map<String, String> response = new LinkedHashMap<>();
        response.put("message", "Claim deleted successfully");
        response.put("id", id.toString());
        return ResponseEntity.ok(response);
    }
}
