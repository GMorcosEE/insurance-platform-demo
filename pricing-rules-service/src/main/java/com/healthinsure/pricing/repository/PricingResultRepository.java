package com.healthinsure.pricing.repository;

import com.healthinsure.pricing.model.PricingResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PricingResultRepository extends JpaRepository<PricingResult, Long> {
    Optional<PricingResult> findByPolicyNumber(String policyNumber);
}
