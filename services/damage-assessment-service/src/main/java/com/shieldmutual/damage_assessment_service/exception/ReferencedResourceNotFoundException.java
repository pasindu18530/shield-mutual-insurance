package com.shieldmutual.damage_assessment_service.exception;

public class ReferencedResourceNotFoundException extends RuntimeException {

    public ReferencedResourceNotFoundException(String message) {
        super(message);
    }
}
