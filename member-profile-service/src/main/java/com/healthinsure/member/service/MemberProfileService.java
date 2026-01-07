package com.healthinsure.member.service;

import com.healthinsure.member.model.MemberProfile;
import com.healthinsure.member.repository.MemberProfileRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class MemberProfileService {
    private final MemberProfileRepository memberProfileRepository;

    public MemberProfileService(MemberProfileRepository memberProfileRepository) {
        this.memberProfileRepository = memberProfileRepository;
    }

    @Cacheable(value = "memberProfiles", key = "#memberName")
    public Optional<MemberProfile> getMemberByName(String memberName) {
        System.out.println("Cache miss - fetching from database: " + memberName);
        return memberProfileRepository.findByMemberName(memberName);
    }

    @Cacheable(value = "memberProfiles", key = "'policy:' + #policyNumber")
    public Optional<MemberProfile> getMemberByPolicyNumber(String policyNumber) {
        System.out.println("Cache miss - fetching from database by policy: " + policyNumber);
        return memberProfileRepository.findByPolicyNumber(policyNumber);
    }

    public List<MemberProfile> getAllMembers() {
        return memberProfileRepository.findAll();
    }

    @Transactional
    @CacheEvict(value = "memberProfiles", allEntries = true)
    public MemberProfile updateMemberProfile(String memberName, String policyNumber, 
                                            String coverageType, Double coverageAmount, 
                                            String status) {
        Optional<MemberProfile> existing = memberProfileRepository.findByMemberName(memberName);
        
        MemberProfile profile;
        if (existing.isPresent()) {
            profile = existing.get();
        } else {
            profile = new MemberProfile();
            profile.setMemberName(memberName);
        }
        
        profile.setPolicyNumber(policyNumber);
        profile.setCoverageType(coverageType);
        profile.setCoverageAmount(coverageAmount);
        profile.setPolicyStatus(status);
        profile.setLastUpdated(LocalDateTime.now());
        
        return memberProfileRepository.save(profile);
    }
}
