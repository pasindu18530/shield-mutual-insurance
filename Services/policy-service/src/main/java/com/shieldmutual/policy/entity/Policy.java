
package com.shieldmutual.policy.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;

// Marks this class as a JPA entity that represents a database table
@Entity
// Maps this entity to the "policies" table in the database
@Table(name = "policies")
public class Policy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "policy_number", nullable = false, unique = true, length = 50)
    @Size(max = 50, message = "policyNumber must be at most 50 characters")
    private String policyNumber;

    @Column(name = "customer_id", nullable = false)
    @NotNull(message = "customerId is required")
    private Long customerId;

    @Column(name = "policy_type", nullable = false, length = 100)
    @NotBlank(message = "policyType is required")
    @Size(max = 100, message = "policyType must be at most 100 characters")
    private String policyType;

    @Column(name = "premium_amount", nullable = false, precision = 12, scale = 2)
    @NotNull(message = "premiumAmount is required")
    @Positive(message = "premiumAmount must be positive")
    private BigDecimal premiumAmount;

    @Column(name = "coverage_amount", nullable = false, precision = 12, scale = 2)
    @NotNull(message = "coverageAmount is required")
    @Positive(message = "coverageAmount must be positive")
    private BigDecimal coverageAmount;

    @Column(name = "start_date", nullable = false)
    @NotNull(message = "startDate is required")
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    @NotNull(message = "endDate is required")
    private LocalDate endDate;

    @Column(name = "status", nullable = false, length = 30)
    @Size(max = 30, message = "status must be at most 30 characters")
    private String status = "ACTIVE";

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public Policy() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public void setPolicyNumber(String policyNumber) {
        this.policyNumber = policyNumber;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getPolicyType() {
        return policyType;
    }

    public void setPolicyType(String policyType) {
        this.policyType = policyType;
    }

    public BigDecimal getPremiumAmount() {
        return premiumAmount;
    }

    public void setPremiumAmount(BigDecimal premiumAmount) {
        this.premiumAmount = premiumAmount;
    }

    public BigDecimal getCoverageAmount() {
        return coverageAmount;
    }

    public void setCoverageAmount(BigDecimal coverageAmount) {
        this.coverageAmount = coverageAmount;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
