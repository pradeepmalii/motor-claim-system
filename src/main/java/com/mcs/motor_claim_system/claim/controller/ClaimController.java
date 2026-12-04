package com.mcs.motor_claim_system.claim.controller;

import com.mcs.motor_claim_system.claim.dto.request.CreateClaimRequest;
import com.mcs.motor_claim_system.claim.dto.response.ClaimResponse;
import com.mcs.motor_claim_system.claim.dto.response.ClaimStatusHistoryResponse;
import com.mcs.motor_claim_system.claim.service.ClaimService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/claims")
public class ClaimController {

    private final ClaimService claimService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ClaimResponse> createClaim(
            @Valid @RequestBody CreateClaimRequest request,
            Authentication authentication) {

        ClaimResponse response = claimService.createClaim(
                request,
                authentication.getName()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);

    }

    @GetMapping("/my-claims")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<ClaimResponse>> getMyClaims(
            Authentication authentication) {

        List<ClaimResponse> response =
                claimService.getMyClaims(authentication.getName());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{claimId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ClaimResponse> getClaimById(
            @PathVariable Long claimId,
            Authentication authentication) {

        ClaimResponse response = claimService.getClaimById(
                claimId,
                authentication.getName()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/track/{claimNumber}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ClaimResponse> trackClaimStatus(
            @PathVariable String claimNumber,
            Authentication authentication) {

        ClaimResponse response = claimService.trackClaimStatus(
                claimNumber,
                authentication.getName()
        );

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{claimId}/cancel")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ClaimResponse> cancelClaim(
            @PathVariable Long claimId,
            Authentication authentication) {

        ClaimResponse response = claimService.cancelClaim(
                claimId,
                authentication.getName()
        );

        return ResponseEntity.ok(response);
    }


    @PatchMapping("/{claimId}/submit")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ClaimResponse> submitClaim(
            @PathVariable Long claimId,
            Authentication authentication) {

        ClaimResponse response = claimService.submitClaim(
                claimId,
                authentication.getName()
        );

        return ResponseEntity.ok(response);
    }


    @GetMapping("/{claimId}/history")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<ClaimStatusHistoryResponse>> getClaimStatusHistory(
            @PathVariable Long claimId,
            Authentication authentication) {

        List<ClaimStatusHistoryResponse> history =
                claimService.getClaimStatusHistory(
                        claimId,
                        authentication.getName()
                );

        return ResponseEntity.ok(history);
    }






}
