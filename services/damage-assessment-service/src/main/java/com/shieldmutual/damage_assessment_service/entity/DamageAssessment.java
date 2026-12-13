package com.shieldmutual.damage_assessment_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "damage_assessments")
public class DamageAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank(message = "Claim ID is required")
    @Column(nullable = false)
    private String claimId;

    @NotBlank(message = "Image ID is required")
    @Column(nullable = false)
    private String imageId;

    @NotBlank(message = "Damage description is required")
    @Size(max = 1000, message = "Damage description must not exceed 1000 characters")
    @Column(nullable = false, length = 1000)
    private String damageDescription;

    @NotBlank(message = "Damage severity is required")
    @Column(nullable = false)
    private String damageSeverity;

    @NotNull(message = "Estimated cost is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Estimated cost must be non-negative")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal estimatedCost;

    @Column(nullable = false)
    private String assessmentStatus;

    @Column(nullable = false, updatable = false)
    private LocalDateTime assessedAt;

    public DamageAssessment() {
    }

    @PrePersist
    protected void onCreate() {
        if (this.assessedAt == null) {
            this.assessedAt = LocalDateTime.now();
        }
        if (this.assessmentStatus == null || this.assessmentStatus.isBlank()) {
            this.assessmentStatus = "PENDING";
        }
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public LocalDateTime getAssessedAt() {
        return assessedAt;
    }

    public void setAssessedAt(LocalDateTime assessedAt) {
        this.assessedAt = assessedAt;
    }
}
