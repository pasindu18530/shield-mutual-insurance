package com.shieldmutual.damage_assessment_service.service;

import com.shieldmutual.damage_assessment_service.dto.CreateAssessmentRequest;
import com.shieldmutual.damage_assessment_service.dto.DamageAssessmentResponse;
import com.shieldmutual.damage_assessment_service.dto.UpdateAssessmentRequest;
import com.shieldmutual.damage_assessment_service.dto.UpdateAssessmentStatusRequest;
import com.shieldmutual.damage_assessment_service.entity.DamageAssessment;
import com.shieldmutual.damage_assessment_service.exception.AssessmentNotFoundException;
import com.shieldmutual.damage_assessment_service.repository.DamageAssessmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DamageAssessmentServiceTest {

    @Mock
    private DamageAssessmentRepository repository;

    @InjectMocks
    private DamageAssessmentService service;

    private DamageAssessment sample;
    private UUID sampleId;

    @BeforeEach
    void setUp() {
        sampleId = UUID.randomUUID();
        sample = new DamageAssessment();
        sample.setId(sampleId);
        sample.setClaimId("CLM-2026-001");
        sample.setImageId("IMG-1001");
        sample.setDamageDescription("Front bumper dent and headlight crack");
        sample.setDamageSeverity("MODERATE");
        sample.setEstimatedCost(new BigDecimal("125000.00"));
        sample.setAssessmentStatus("PENDING");
        sample.setAssessedAt(LocalDateTime.now());
    }

    @Test
    void createAssessment_savesAndReturnsResponse() {
        CreateAssessmentRequest request = new CreateAssessmentRequest();
        request.setClaimId("CLM-2026-001");
        request.setImageId("IMG-1001");
        request.setDamageDescription("Front bumper dent");
        request.setDamageSeverity("moderate");
        request.setEstimatedCost(new BigDecimal("125000.00"));

        when(repository.save(any(DamageAssessment.class))).thenReturn(sample);

        DamageAssessmentResponse response = service.createAssessment(request);

        assertEquals(sampleId, response.id());
        assertEquals("MODERATE", response.damageSeverity());
        verify(repository).save(any(DamageAssessment.class));
    }

    @Test
    void getAllAssessments_returnsList() {
        when(repository.findAllByOrderByAssessedAtDesc()).thenReturn(List.of(sample));
        assertEquals(1, service.getAllAssessments().size());
    }

    @Test
    void getAssessmentById_whenMissing_throwsNotFound() {
        when(repository.findById(sampleId)).thenReturn(Optional.empty());
        assertThrows(AssessmentNotFoundException.class, () -> service.getAssessmentById(sampleId));
    }

    @Test
    void getAssessmentsByClaimId_returnsList() {
        when(repository.findByClaimIdOrderByAssessedAtDesc("CLM-2026-001")).thenReturn(List.of(sample));
        assertEquals(1, service.getAssessmentsByClaimId("CLM-2026-001").size());
    }

    @Test
    void updateAssessment_updatesFields() {
        UpdateAssessmentRequest request = new UpdateAssessmentRequest();
        request.setClaimId("CLM-2026-001");
        request.setImageId("IMG-1001");
        request.setDamageDescription("Updated description");
        request.setDamageSeverity("high");
        request.setEstimatedCost(new BigDecimal("200000.00"));
        request.setAssessmentStatus("completed");

        when(repository.findById(sampleId)).thenReturn(Optional.of(sample));
        when(repository.save(any(DamageAssessment.class))).thenAnswer(inv -> inv.getArgument(0));

        DamageAssessmentResponse response = service.updateAssessment(sampleId, request);
        assertEquals("HIGH", response.damageSeverity());
        assertEquals("COMPLETED", response.assessmentStatus());
    }

    @Test
    void updateAssessmentStatus_updatesStatus() {
        UpdateAssessmentStatusRequest request = new UpdateAssessmentStatusRequest();
        request.setAssessmentStatus("approved");

        when(repository.findById(sampleId)).thenReturn(Optional.of(sample));
        when(repository.save(any(DamageAssessment.class))).thenAnswer(inv -> inv.getArgument(0));

        DamageAssessmentResponse response = service.updateAssessmentStatus(sampleId, request);
        assertEquals("APPROVED", response.assessmentStatus());
    }

    @Test
    void deleteAssessment_deletesEntity() {
        when(repository.findById(sampleId)).thenReturn(Optional.of(sample));
        service.deleteAssessment(sampleId);
        verify(repository).delete(sample);
    }
}
