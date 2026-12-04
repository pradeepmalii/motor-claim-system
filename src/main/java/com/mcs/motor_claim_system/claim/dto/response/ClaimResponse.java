
package com.mcs.motor_claim_system.claim.dto.response;

import com.mcs.motor_claim_system.claim.entity.ClaimStatus;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class ClaimResponse {

    private Long id;
    private String claimNumber;
    private String vehicleNumber;
    private String claimantName;
    private String policyNumber;
    private LocalDate incidentDate;
    private BigDecimal claimAmount;
    private ClaimStatus status;
    private LocalDateTime createdAt;
}
