package com.shieldmutual.damage_assessment_service.controller;

import com.shieldmutual.damage_assessment_service.dto.CreateAssessmentRequest;
import com.shieldmutual.damage_assessment_service.dto.DamageAssessmentResponse;
import com.shieldmutual.damage_assessment_service.dto.UpdateAssessmentRequest;
import com.shieldmutual.damage_assessment_service.dto.UpdateAssessmentStatusRequest;
import com.shieldmutual.damage_assessment_service.service.DamageAssessmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/assessments")
public class DamageAssessmentController {

    private final DamageAssessmentService assessmentService;

    public DamageAssessmentController(DamageAssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "service", "Damage Assessment Service",
                "status", "UP",
                "message", "Damage Assessment Service is running successfully"
        ));
    }

    @PostMapping
    public ResponseEntity<DamageAssessmentResponse> createAssessment(
            @Valid @RequestBody CreateAssessmentRequest request) {
        DamageAssessmentResponse response = assessmentService.createAssessment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<DamageAssessmentResponse>> getAllAssessments() {
        return ResponseEntity.ok(assessmentService.getAllAssessments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DamageAssessmentResponse> getAssessmentById(@PathVariable UUID id) {
        return ResponseEntity.ok(assessmentService.getAssessmentById(id));
    }

    @GetMapping("/claim/{claimId}")
    public ResponseEntity<List<DamageAssessmentResponse>> getAssessmentsByClaimId(
            @PathVariable String claimId) {
        return ResponseEntity.ok(assessmentService.getAssessmentsByClaimId(claimId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DamageAssessmentResponse> updateAssessment(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAssessmentRequest request) {
        return ResponseEntity.ok(assessmentService.updateAssessment(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<DamageAssessmentResponse> updateAssessmentStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAssessmentStatusRequest request) {
        return ResponseEntity.ok(assessmentService.updateAssessmentStatus(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteAssessment(@PathVariable UUID id) {
        assessmentService.deleteAssessment(id);
        return ResponseEntity.ok(Map.of(
                "message", "Damage assessment deleted successfully",
                "id", id.toString()
        ));
    }
}
