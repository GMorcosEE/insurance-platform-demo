package com.healthinsure.pricing.controller;

import com.healthinsure.pricing.model.PricingResult;
import com.healthinsure.pricing.repository.PricingResultRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pricing")
public class PricingController {
    private final PricingResultRepository pricingResultRepository;

    public PricingController(PricingResultRepository pricingResultRepository) {
        this.pricingResultRepository = pricingResultRepository;
    }

    @GetMapping("/policy/{policyNumber}")
    public ResponseEntity<PricingResult> getPricingByPolicyNumber(@PathVariable String policyNumber) {
        return pricingResultRepository.findByPolicyNumber(policyNumber)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<PricingResult>> getAllPricingResults() {
        return ResponseEntity.ok(pricingResultRepository.findAll());
    }
}
