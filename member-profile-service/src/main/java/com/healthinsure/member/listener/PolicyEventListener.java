package com.healthinsure.member.listener;

import com.healthinsure.member.event.PolicyUpdatedEvent;
import com.healthinsure.member.service.MemberProfileService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PolicyEventListener {
    private final MemberProfileService memberProfileService;

    public PolicyEventListener(MemberProfileService memberProfileService) {
        this.memberProfileService = memberProfileService;
    }

    @KafkaListener(topics = "policy-updates", groupId = "member-profile-group")
    public void handlePolicyUpdated(PolicyUpdatedEvent event) {
        System.out.println("Received PolicyUpdatedEvent for member: " + event.getMemberName());
        memberProfileService.updateMemberProfile(
            event.getMemberName(),
            event.getPolicyNumber(),
            event.getCoverageType(),
            event.getCoverageAmount(),
            event.getStatus()
        );
        System.out.println("Updated member profile and invalidated cache for: " + event.getMemberName());
    }
}
