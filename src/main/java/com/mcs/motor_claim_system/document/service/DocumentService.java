package com.mcs.motor_claim_system.document.service;

import com.mcs.motor_claim_system.document.dto.request.ClaimDocumentUploadRequest;
import com.mcs.motor_claim_system.document.dto.response.ClaimDocumentResponse;

import java.util.List;

public interface DocumentService {

    List<String> uploadClaimDocuments(
            Long claimId,
            ClaimDocumentUploadRequest request,
            String email
    );

    List<ClaimDocumentResponse> getClaimDocuments(
            Long claimId,
            String email
    );
}
