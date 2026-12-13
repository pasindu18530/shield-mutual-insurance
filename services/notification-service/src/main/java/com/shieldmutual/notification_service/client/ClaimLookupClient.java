package com.shieldmutual.notification_service.client;

import com.shieldmutual.notification_service.exception.ReferencedClaimNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

@Component
public class ClaimLookupClient {

    private final RestClient restClient;
    private final String claimServiceUrl;

    public ClaimLookupClient(@Value("${services.claim-service.url:}") String claimServiceUrl) {
        this.claimServiceUrl = claimServiceUrl == null ? "" : claimServiceUrl.trim();
        this.restClient = RestClient.create();
    }

    public void verifyClaimExists(String claimId) {
        if (claimServiceUrl.isBlank()) {
            return;
        }
        String path = isUuid(claimId) ? "/api/claims/" + claimId : "/api/claims/number/" + claimId;
        try {
            restClient.get().uri(claimServiceUrl + path).retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ReferencedClaimNotFoundException(claimId);
        } catch (RestClientException ex) {
            throw new IllegalStateException("Unable to verify claim with Claim Service: " + ex.getMessage(), ex);
        }
    }

    private boolean isUuid(String value) {
        try {
            UUID.fromString(value);
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
