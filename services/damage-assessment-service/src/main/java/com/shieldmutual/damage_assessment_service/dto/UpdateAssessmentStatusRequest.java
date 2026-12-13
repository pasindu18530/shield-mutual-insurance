package com.shieldmutual.damage_assessment_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdateAssessmentStatusRequest {

    @NotBlank(message = "Assessment status is required")
    @Size(max = 50, message = "Assessment status must not exceed 50 characters")
    private String assessmentStatus;

    public UpdateAssessmentStatusRequest() {
    }

    public String getAssessmentStatus() {
        return assessmentStatus;
    }

    public void setAssessmentStatus(String assessmentStatus) {
        this.assessmentStatus = assessmentStatus;
    }
}
