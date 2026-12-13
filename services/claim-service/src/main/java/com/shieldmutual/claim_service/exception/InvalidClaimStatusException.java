package com.shieldmutual.claim_service.exception;

public class InvalidClaimStatusException extends RuntimeException {

    public InvalidClaimStatusException(String message) {
        super(message);
    }
}
