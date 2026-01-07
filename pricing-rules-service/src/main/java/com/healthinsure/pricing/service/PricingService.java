package com.healthinsure.pricing.service;

import com.healthinsure.pricing.event.PolicyUpdatedEvent;
import com.healthinsure.pricing.model.PricingResult;
import com.healthinsure.pricing.repository.PricingResultRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PricingService {
    private final PricingResultRepository pricingResultRepository;

    @Value("${pricing.rules.basic-multiplier}")
    private Double basicMultiplier;

    @Value("${pricing.rules.premium-multiplier}")
    private Double premiumMultiplier;

    @Value("${pricing.rules.comprehensive-multiplier}")
    private Double comprehensiveMultiplier;

    public PricingService(PricingResultRepository pricingResultRepository) {
        this.pricingResultRepository = pricingResultRepository;
    }

    @Transactional
    public PricingResult calculatePricing(PolicyUpdatedEvent event) {
        double multiplier = getMultiplierForCoverageType(event.getCoverageType());
        double premium = event.getCoverageAmount() * multiplier * 0.01;

        PricingResult result = new PricingResult();
        result.setPolicyId(event.getPolicyId());
        result.setPolicyNumber(event.getPolicyNumber());
        result.setCoverageType(event.getCoverageType());
        result.setCoverageAmount(event.getCoverageAmount());
        result.setMultiplier(multiplier);
        result.setCalculatedPremium(premium);
        result.setCalculatedAt(LocalDateTime.now());

        return pricingResultRepository.save(result);
    }

    private double getMultiplierForCoverageType(String coverageType) {
        return switch (coverageType.toLowerCase()) {
            case "basic" -> basicMultiplier;
            case "premium" -> premiumMultiplier;
            case "comprehensive" -> comprehensiveMultiplier;
            default -> basicMultiplier;
        };
    }
}
