package com.healthinsure.member.repository;

import com.healthinsure.member.model.MemberProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MemberProfileRepository extends JpaRepository<MemberProfile, Long> {
    Optional<MemberProfile> findByMemberName(String memberName);
    Optional<MemberProfile> findByPolicyNumber(String policyNumber);
}
