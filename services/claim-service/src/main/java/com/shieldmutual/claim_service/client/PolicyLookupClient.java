package com.shieldmutual.claim_service.client;

import com.shieldmutual.claim_service.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

@Component
public class PolicyLookupClient {

    private final RestClient restClient;
    private final String policyServiceUrl;

    public PolicyLookupClient(@Value("${services.policy-service.url:}") String policyServiceUrl) {
        this.policyServiceUrl = policyServiceUrl == null ? "" : policyServiceUrl.trim();
        this.restClient = RestClient.create();
    }

    public void verifyPolicyExists(String policyNumber) {
        if (policyServiceUrl.isBlank()) {
            return;
        }
        try {
            List<Map<String, Object>> policies = restClient.get()
                    .uri(policyServiceUrl + "/api/policies")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            boolean exists = policies != null && policies.stream()
                    .map(p -> p.get("policyNumber"))
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .anyMatch(pn -> pn.equalsIgnoreCase(policyNumber));

            if (!exists) {
                throw new ResourceNotFoundException("Policy not found with policy number: " + policyNumber);
            }
        } catch (ResourceNotFoundException ex) {
            throw ex;
        } catch (RestClientException ex) {
            throw new IllegalStateException("Unable to verify policy with Policy Service: " + ex.getMessage(), ex);
        }
    }
}
