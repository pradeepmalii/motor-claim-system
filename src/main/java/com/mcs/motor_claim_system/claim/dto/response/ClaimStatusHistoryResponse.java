package com.mcs.motor_claim_system.claim.dto.response;

import com.mcs.motor_claim_system.claim.entity.ClaimStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ClaimStatusHistoryResponse {

    private Long id;

    private ClaimStatus oldStatus;

    private ClaimStatus newStatus;

    private String remarks;

    private String changedBy;

    private LocalDateTime changedAt;

}
