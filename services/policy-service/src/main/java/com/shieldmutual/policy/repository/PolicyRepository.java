
package com.shieldmutual.policy.repository;

import com.shieldmutual.policy.entity.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PolicyRepository extends JpaRepository<Policy, Long> {
    boolean existsByPolicyNumber(String policyNumber);
    boolean existsByPolicyNumberAndIdNot(String policyNumber, Long id);
}
