package com.shieldmutual.claim_service.repository;

import com.shieldmutual.claim_service.entity.Claim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClaimRepository extends JpaRepository<Claim, UUID> {

    Optional<Claim> findByClaimNumberIgnoreCase(String claimNumber);

    boolean existsByClaimNumberIgnoreCase(String claimNumber);

    List<Claim> findAllByOrderByCreatedAtDesc();
}
