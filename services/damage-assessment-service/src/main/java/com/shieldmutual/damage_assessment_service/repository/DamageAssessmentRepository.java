package com.shieldmutual.damage_assessment_service.repository;

import com.shieldmutual.damage_assessment_service.entity.DamageAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DamageAssessmentRepository extends JpaRepository<DamageAssessment, UUID> {

    List<DamageAssessment> findAllByOrderByAssessedAtDesc();

    List<DamageAssessment> findByClaimIdOrderByAssessedAtDesc(String claimId);
}
