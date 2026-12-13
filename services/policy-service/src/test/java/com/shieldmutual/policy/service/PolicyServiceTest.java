package com.shieldmutual.policy.service;

import com.shieldmutual.policy.entity.Policy;
import com.shieldmutual.policy.exception.DuplicatePolicyNumberException;
import com.shieldmutual.policy.exception.InvalidPolicyException;
import com.shieldmutual.policy.repository.PolicyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PolicyServiceTest {

    @Mock
    private PolicyRepository policyRepository;

    private PolicyService policyService;

    @BeforeEach
    void setUp() {
        policyService = new PolicyService(policyRepository);
    }

    @Test
    void createPolicyGeneratesUniquePolicyNumberAndDefaultsStatus() {
        Policy policy = validPolicy();
        when(policyRepository.saveAndFlush(any(Policy.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Policy saved = policyService.createPolicy(policy);

        ArgumentCaptor<Policy> captor = ArgumentCaptor.forClass(Policy.class);
        verify(policyRepository).saveAndFlush(captor.capture());
        assertTrue(captor.getValue().getPolicyNumber().matches("POL-[A-F0-9]{32}"));
        assertEquals("ACTIVE", saved.getStatus());
    }

    @Test
    void createPolicyRejectsDuplicatePolicyNumber() {
        Policy policy = validPolicy();
        policy.setPolicyNumber("POL-EXISTING");
        when(policyRepository.existsByPolicyNumber("POL-EXISTING")).thenReturn(true);

        assertThrows(DuplicatePolicyNumberException.class, () -> policyService.createPolicy(policy));
    }

    @Test
    void createPolicyRejectsEndDateOnOrBeforeStartDate() {
        Policy policy = validPolicy();
        policy.setEndDate(policy.getStartDate());

        assertThrows(InvalidPolicyException.class, () -> policyService.createPolicy(policy));
    }

    private Policy validPolicy() {
        Policy policy = new Policy();
        policy.setCustomerId(1L);
        policy.setPolicyType("HEALTH");
        policy.setPremiumAmount(new BigDecimal("5000.00"));
        policy.setCoverageAmount(new BigDecimal("500000.00"));
        policy.setStartDate(LocalDate.of(2026, 1, 1));
        policy.setEndDate(LocalDate.of(2027, 1, 1));
        return policy;
    }
}
