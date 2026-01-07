package com.healthinsure.policy.event;

import java.time.LocalDateTime;

public class PolicyUpdatedEvent {
    private Long policyId;
    private String policyNumber;
    private String memberName;
    private String coverageType;
    private Double coverageAmount;
    private String status;
    private LocalDateTime updatedAt;

    public PolicyUpdatedEvent() {
    }

    public PolicyUpdatedEvent(Long policyId, String policyNumber, String memberName, 
                             String coverageType, Double coverageAmount, String status, 
                             LocalDateTime updatedAt) {
        this.policyId = policyId;
        this.policyNumber = policyNumber;
        this.memberName = memberName;
        this.coverageType = coverageType;
        this.coverageAmount = coverageAmount;
        this.status = status;
        this.updatedAt = updatedAt;
    }

    public Long getPolicyId() {
        return policyId;
    }

    public void setPolicyId(Long policyId) {
        this.policyId = policyId;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public void setPolicyNumber(String policyNumber) {
        this.policyNumber = policyNumber;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getCoverageType() {
        return coverageType;
    }

    public void setCoverageType(String coverageType) {
        this.coverageType = coverageType;
    }

    public Double getCoverageAmount() {
        return coverageAmount;
    }

    public void setCoverageAmount(Double coverageAmount) {
        this.coverageAmount = coverageAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
