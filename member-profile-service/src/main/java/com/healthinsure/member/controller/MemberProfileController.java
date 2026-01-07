package com.healthinsure.member.controller;

import com.healthinsure.member.model.MemberProfile;
import com.healthinsure.member.service.MemberProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberProfileController {
    private final MemberProfileService memberProfileService;

    public MemberProfileController(MemberProfileService memberProfileService) {
        this.memberProfileService = memberProfileService;
    }

    @GetMapping("/{memberName}")
    public ResponseEntity<MemberProfile> getMemberByName(@PathVariable String memberName) {
        return memberProfileService.getMemberByName(memberName)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/policy/{policyNumber}")
    public ResponseEntity<MemberProfile> getMemberByPolicyNumber(@PathVariable String policyNumber) {
        return memberProfileService.getMemberByPolicyNumber(policyNumber)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<MemberProfile>> getAllMembers() {
        return ResponseEntity.ok(memberProfileService.getAllMembers());
    }
}
