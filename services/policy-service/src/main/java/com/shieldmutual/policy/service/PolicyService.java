
package com.shieldmutual.policy.service;

import com.shieldmutual.policy.entity.Policy;
import com.shieldmutual.policy.exception.DuplicatePolicyNumberException;
import com.shieldmutual.policy.exception.InvalidPolicyException;
import com.shieldmutual.policy.exception.PolicyNotFoundException;
import com.shieldmutual.policy.repository.PolicyRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class PolicyService {

    private final PolicyRepository policyRepository;

    public PolicyService(PolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    // Get all policies
    public List<Policy> getAllPolicies() {
        return policyRepository.findAll();
    }

    public Policy getPolicyById(Long id) {
        return policyRepository.findById(id)
                .orElseThrow(() -> new PolicyNotFoundException(id));
    }

    @Transactional
    public Policy createPolicy(Policy policy) {
        validatePolicy(policy);

        String policyNumber = normalizePolicyNumber(policy.getPolicyNumber());
        if (policyNumber == null) {
            policyNumber = generatePolicyNumber();
        }

        ensurePolicyNumberIsAvailable(policyNumber, null);
        policy.setId(null);
        policy.setPolicyNumber(policyNumber);
        policy.setStatus(normalizeStatus(policy.getStatus()));

        return save(policy);
    }

    @Transactional
    public Policy updatePolicy(Long id, Policy updates) {
        Policy existing = getPolicyById(id);
        validatePolicy(updates);

        String policyNumber = normalizePolicyNumber(updates.getPolicyNumber());
        if (policyNumber == null) {
            policyNumber = existing.getPolicyNumber();
        }

        ensurePolicyNumberIsAvailable(policyNumber, id);
        existing.setPolicyNumber(policyNumber);
        existing.setCustomerId(updates.getCustomerId());
        existing.setPolicyType(updates.getPolicyType().trim());
        existing.setPremiumAmount(updates.getPremiumAmount());
        existing.setCoverageAmount(updates.getCoverageAmount());
        existing.setStartDate(updates.getStartDate());
        existing.setEndDate(updates.getEndDate());
        existing.setStatus(normalizeStatus(updates.getStatus()));

        return save(existing);
    }

    @Transactional
    public void deletePolicy(Long id) {
        Policy policy = getPolicyById(id);
        policyRepository.delete(policy);
    }

    private Policy save(Policy policy) {
        try {
            return policyRepository.saveAndFlush(policy);
        } catch (DataIntegrityViolationException exception) {
            if (isPolicyNumberViolation(exception)) {
                throw new DuplicatePolicyNumberException(policy.getPolicyNumber());
            }
            throw exception;
        }
    }

    private void validatePolicy(Policy policy) {
        if (policy.getCustomerId() == null) {
            throw new InvalidPolicyException("customerId is required");
        }
        if (policy.getPolicyType() == null || policy.getPolicyType().trim().isEmpty()) {
            throw new InvalidPolicyException("policyType is required");
        }
        if (policy.getPremiumAmount() == null || policy.getPremiumAmount().signum() <= 0) {
            throw new InvalidPolicyException("premiumAmount must be positive");
        }
        if (policy.getCoverageAmount() == null || policy.getCoverageAmount().signum() <= 0) {
            throw new InvalidPolicyException("coverageAmount must be positive");
        }
        if (policy.getStartDate() == null) {
            throw new InvalidPolicyException("startDate is required");
        }
        if (policy.getEndDate() == null) {
            throw new InvalidPolicyException("endDate is required");
        }
        if (!policy.getEndDate().isAfter(policy.getStartDate())) {
            throw new InvalidPolicyException("endDate must be after startDate");
        }

        String policyNumber = normalizePolicyNumber(policy.getPolicyNumber());
        if (policyNumber != null && policyNumber.length() > 50) {
            throw new InvalidPolicyException("policyNumber must be at most 50 characters");
        }
        if (policy.getStatus() != null && policy.getStatus().trim().length() > 30) {
            throw new InvalidPolicyException("status must be at most 30 characters");
        }
    }

    private void ensurePolicyNumberIsAvailable(String policyNumber, Long id) {
        boolean exists = id == null
                ? policyRepository.existsByPolicyNumber(policyNumber)
                : policyRepository.existsByPolicyNumberAndIdNot(policyNumber, id);
        if (exists) {
            throw new DuplicatePolicyNumberException(policyNumber);
        }
    }

    private String generatePolicyNumber() {
        String policyNumber;
        do {
            policyNumber = "POL-" + UUID.randomUUID().toString().replace("-", "")
                    .toUpperCase(Locale.ROOT);
        } while (policyRepository.existsByPolicyNumber(policyNumber));
        return policyNumber;
    }

    private String normalizePolicyNumber(String policyNumber) {
        if (policyNumber == null) {
            return null;
        }
        String normalized = policyNumber.trim();
        if (normalized.isEmpty()) {
            return null;
        }
        return normalized;
    }

    private String normalizeStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return "ACTIVE";
        }
        return status.trim();
    }

    private boolean isPolicyNumberViolation(DataIntegrityViolationException exception) {
        Throwable cause = exception.getMostSpecificCause();
        return cause instanceof SQLException sqlException
                && "23505".equals(sqlException.getSQLState());
    }
}
