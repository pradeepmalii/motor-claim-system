package com.mcs.motor_claim_system.claim.service;

import com.mcs.motor_claim_system.claim.dto.request.CreateClaimRequest;
import com.mcs.motor_claim_system.claim.dto.response.ClaimResponse;
import com.mcs.motor_claim_system.claim.dto.response.ClaimStatusHistoryResponse;
import jakarta.validation.Valid;

import java.util.List;

public interface ClaimService {
    ClaimResponse createClaim(CreateClaimRequest request, String email);

    ClaimResponse getClaimById(Long claimId, String email);

    List<ClaimResponse> getMyClaims(String email);

    ClaimResponse trackClaimStatus(String claimNumber, String email);

    ClaimResponse cancelClaim(Long claimId, String email);

    ClaimResponse submitClaim(Long claimId, String email);

    List<ClaimStatusHistoryResponse> getClaimStatusHistory(
            Long claimId,
            String email
    );
}
