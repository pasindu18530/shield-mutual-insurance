package com.shieldmutual.damage_assessment_service.service;

import com.shieldmutual.damage_assessment_service.client.ServiceReferenceClient;
import com.shieldmutual.damage_assessment_service.dto.CreateAssessmentRequest;
import com.shieldmutual.damage_assessment_service.dto.DamageAssessmentResponse;
import com.shieldmutual.damage_assessment_service.dto.UpdateAssessmentRequest;
import com.shieldmutual.damage_assessment_service.dto.UpdateAssessmentStatusRequest;
import com.shieldmutual.damage_assessment_service.entity.DamageAssessment;
import com.shieldmutual.damage_assessment_service.exception.AssessmentNotFoundException;
import com.shieldmutual.damage_assessment_service.repository.DamageAssessmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class DamageAssessmentService {

    private final DamageAssessmentRepository repository;
    private final ServiceReferenceClient referenceClient;

    public DamageAssessmentService(DamageAssessmentRepository repository) {
        this(repository, null);
    }

    @Autowired
    public DamageAssessmentService(DamageAssessmentRepository repository, ServiceReferenceClient referenceClient) {
        this.repository = repository;
        this.referenceClient = referenceClient;
    }

    public DamageAssessmentResponse createAssessment(CreateAssessmentRequest request) {
        String claimId = request.getClaimId().trim();
        String imageId = request.getImageId().trim();
        if (referenceClient != null) {
            referenceClient.verifyClaimExists(claimId);
            referenceClient.verifyImageReference(claimId, imageId);
        }

        DamageAssessment assessment = new DamageAssessment();
        assessment.setClaimId(claimId);
        assessment.setImageId(imageId);
        assessment.setDamageDescription(request.getDamageDescription().trim());
        assessment.setDamageSeverity(request.getDamageSeverity().trim().toUpperCase());
        assessment.setEstimatedCost(request.getEstimatedCost());

        if (request.getAssessmentStatus() != null && !request.getAssessmentStatus().isBlank()) {
            assessment.setAssessmentStatus(request.getAssessmentStatus().trim().toUpperCase());
        }

        DamageAssessment saved = repository.save(assessment);
        return DamageAssessmentResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<DamageAssessmentResponse> getAllAssessments() {
        return repository.findAllByOrderByAssessedAtDesc()
                .stream()
                .map(DamageAssessmentResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public DamageAssessmentResponse getAssessmentById(UUID id) {
        return DamageAssessmentResponse.fromEntity(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<DamageAssessmentResponse> getAssessmentsByClaimId(String claimId) {
        return repository.findByClaimIdOrderByAssessedAtDesc(claimId.trim())
                .stream()
                .map(DamageAssessmentResponse::fromEntity)
                .toList();
    }

    public DamageAssessmentResponse updateAssessment(UUID id, UpdateAssessmentRequest request) {
        DamageAssessment assessment = findOrThrow(id);
        assessment.setClaimId(request.getClaimId().trim());
        assessment.setImageId(request.getImageId().trim());
        assessment.setDamageDescription(request.getDamageDescription().trim());
        assessment.setDamageSeverity(request.getDamageSeverity().trim().toUpperCase());
        assessment.setEstimatedCost(request.getEstimatedCost());
        assessment.setAssessmentStatus(request.getAssessmentStatus().trim().toUpperCase());

        DamageAssessment updated = repository.save(assessment);
        return DamageAssessmentResponse.fromEntity(updated);
    }

    public DamageAssessmentResponse updateAssessmentStatus(UUID id, UpdateAssessmentStatusRequest request) {
        DamageAssessment assessment = findOrThrow(id);
        assessment.setAssessmentStatus(request.getAssessmentStatus().trim().toUpperCase());
        DamageAssessment updated = repository.save(assessment);
        return DamageAssessmentResponse.fromEntity(updated);
    }

    public void deleteAssessment(UUID id) {
        DamageAssessment assessment = findOrThrow(id);
        repository.delete(assessment);
    }

    private DamageAssessment findOrThrow(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new AssessmentNotFoundException(id));
    }
}
