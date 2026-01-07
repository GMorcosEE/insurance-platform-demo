package com.healthinsure.pricing.listener;

import com.healthinsure.pricing.event.PolicyUpdatedEvent;
import com.healthinsure.pricing.model.PricingResult;
import com.healthinsure.pricing.service.PricingService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PolicyEventListener {
    private final PricingService pricingService;

    public PolicyEventListener(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    @KafkaListener(topics = "policy-updates", groupId = "pricing-rules-group")
    public void handlePolicyUpdated(PolicyUpdatedEvent event) {
        System.out.println("Received PolicyUpdatedEvent for policy: " + event.getPolicyNumber());
        PricingResult result = pricingService.calculatePricing(event);
        System.out.println("Calculated premium: " + result.getCalculatedPremium() + 
                         " for policy: " + result.getPolicyNumber());
    }
}
