package com.shieldmutual.damage_assessment_service.exception;

import java.util.UUID;

public class AssessmentNotFoundException extends RuntimeException {

    public AssessmentNotFoundException(UUID id) {
        super("Damage assessment not found with ID: " + id);
    }
}
