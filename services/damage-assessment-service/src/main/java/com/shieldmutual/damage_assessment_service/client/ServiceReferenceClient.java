package com.shieldmutual.damage_assessment_service.client;

import com.shieldmutual.damage_assessment_service.exception.ReferencedResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

@Component
public class ServiceReferenceClient {

    private final RestClient restClient;
    private final String claimServiceUrl;
    private final String imageServiceUrl;

    public ServiceReferenceClient(
            @Value("${services.claim-service.url:}") String claimServiceUrl,
            @Value("${services.image-service.url:}") String imageServiceUrl) {
        this.claimServiceUrl = claimServiceUrl == null ? "" : claimServiceUrl.trim();
        this.imageServiceUrl = imageServiceUrl == null ? "" : imageServiceUrl.trim();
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
            throw new ReferencedResourceNotFoundException("Claim not found: " + claimId);
        } catch (RestClientException ex) {
            throw new IllegalStateException("Unable to verify claim with Claim Service: " + ex.getMessage(), ex);
        }
    }

    public void verifyImageReference(String claimId, String imageId) {
        if (imageServiceUrl.isBlank()) {
            return;
        }
        try {
            if (isUuid(imageId)) {
                restClient.get().uri(imageServiceUrl + "/api/images/" + imageId).retrieve().toBodilessEntity();
            } else {
                // Query image metadata list for the claim to verify Image Service connectivity
                restClient.get().uri(imageServiceUrl + "/api/images/claim/" + claimId).retrieve().toBodilessEntity();
            }
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ReferencedResourceNotFoundException("Image not found with ID: " + imageId);
        } catch (RestClientException ex) {
            throw new IllegalStateException("Unable to verify image with Image Service: " + ex.getMessage(), ex);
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
