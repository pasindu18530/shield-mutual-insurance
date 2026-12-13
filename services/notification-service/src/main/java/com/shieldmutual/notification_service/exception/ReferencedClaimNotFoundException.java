package com.shieldmutual.notification_service.exception;

public class ReferencedClaimNotFoundException extends RuntimeException {

    public ReferencedClaimNotFoundException(String claimId) {
        super("Claim not found with ID or number: " + claimId);
    }
}
