package com.healthinsure.policy.service;

import com.healthinsure.policy.event.PolicyUpdatedEvent;
import com.healthinsure.policy.model.Policy;
import com.healthinsure.policy.repository.PolicyRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PolicyService {
    private final PolicyRepository policyRepository;
    private final KafkaTemplate<String, PolicyUpdatedEvent> kafkaTemplate;
    private static final String TOPIC = "policy-updates";

    public PolicyService(PolicyRepository policyRepository, 
                        KafkaTemplate<String, PolicyUpdatedEvent> kafkaTemplate) {
        this.policyRepository = policyRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public Policy createPolicy(Policy policy) {
        policy.setCreatedAt(LocalDateTime.now());
        policy.setUpdatedAt(LocalDateTime.now());
        Policy savedPolicy = policyRepository.save(policy);
        publishPolicyUpdatedEvent(savedPolicy);
        return savedPolicy;
    }

    @Transactional
    public Policy updatePolicy(Long id, Policy policyDetails) {
        Policy policy = policyRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Policy not found"));
        
        policy.setMemberName(policyDetails.getMemberName());
        policy.setCoverageType(policyDetails.getCoverageType());
        policy.setCoverageAmount(policyDetails.getCoverageAmount());
        policy.setStatus(policyDetails.getStatus());
        policy.setUpdatedAt(LocalDateTime.now());
        
        Policy updatedPolicy = policyRepository.save(policy);
        publishPolicyUpdatedEvent(updatedPolicy);
        return updatedPolicy;
    }

    public Optional<Policy> getPolicyById(Long id) {
        return policyRepository.findById(id);
    }

    public Optional<Policy> getPolicyByNumber(String policyNumber) {
        return policyRepository.findByPolicyNumber(policyNumber);
    }

    public List<Policy> getAllPolicies() {
        return policyRepository.findAll();
    }

    private void publishPolicyUpdatedEvent(Policy policy) {
        PolicyUpdatedEvent event = new PolicyUpdatedEvent(
            policy.getId(),
            policy.getPolicyNumber(),
            policy.getMemberName(),
            policy.getCoverageType(),
            policy.getCoverageAmount(),
            policy.getStatus(),
            policy.getUpdatedAt()
        );
        kafkaTemplate.send(TOPIC, policy.getPolicyNumber(), event);
    }
}
