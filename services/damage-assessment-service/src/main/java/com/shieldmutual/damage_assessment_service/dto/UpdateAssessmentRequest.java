package com.shieldmutual.damage_assessment_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class UpdateAssessmentRequest {

    @NotBlank(message = "Claim ID is required")
    @Size(max = 100, message = "Claim ID must not exceed 100 characters")
    private String claimId;

    @NotBlank(message = "Image ID is required")
    @Size(max = 100, message = "Image ID must not exceed 100 characters")
    private String imageId;

    @NotBlank(message = "Damage description is required")
    @Size(max = 1000, message = "Damage description must not exceed 1000 characters")
    private String damageDescription;

    @NotBlank(message = "Damage severity is required")
    @Size(max = 50, message = "Damage severity must not exceed 50 characters")
    private String damageSeverity;

    @NotNull(message = "Estimated cost is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Estimated cost must be non-negative")
    private BigDecimal estimatedCost;

    @NotBlank(message = "Assessment status is required")
    @Size(max = 50, message = "Assessment status must not exceed 50 characters")
    private String assessmentStatus;

    public UpdateAssessmentRequest() {
    }

    public String getClaimId() {
        return claimId;
    }

    public void setClaimId(String claimId) {
        this.claimId = claimId;
    }

    public String getImageId() {
        return imageId;
    }

    public void setImageId(String imageId) {
        this.imageId = imageId;
    }

    public String getDamageDescription() {
        return damageDescription;
    }

    public void setDamageDescription(String damageDescription) {
        this.damageDescription = damageDescription;
    }

    public String getDamageSeverity() {
        return damageSeverity;
    }

    public void setDamageSeverity(String damageSeverity) {
        this.damageSeverity = damageSeverity;
    }

    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(BigDecimal estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public String getAssessmentStatus() {
        return assessmentStatus;
    }

    public void setAssessmentStatus(String assessmentStatus) {
        this.assessmentStatus = assessmentStatus;
    }
}
