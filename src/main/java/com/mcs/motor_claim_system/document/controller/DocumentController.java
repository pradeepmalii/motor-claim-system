package com.mcs.motor_claim_system.document.controller;

import com.mcs.motor_claim_system.document.dto.request.ClaimDocumentUploadRequest;
import com.mcs.motor_claim_system.document.dto.response.ClaimDocumentResponse;
import com.mcs.motor_claim_system.document.service.DocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/claims")
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping(
            value = "/{claimId}/documents",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<String>> uploadClaimDocuments(
            @PathVariable Long claimId,
            @Valid @ModelAttribute ClaimDocumentUploadRequest request,
            Authentication authentication) {

        List<String> uploadedFiles = documentService.uploadClaimDocuments(
                claimId,
                request,
                authentication.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(uploadedFiles);
    }

    @GetMapping("/{claimId}/documents")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<ClaimDocumentResponse>> getClaimDocuments(
            @PathVariable Long claimId,
            Authentication authentication) {

        List<ClaimDocumentResponse> documents = documentService.getClaimDocuments(
                claimId,
                authentication.getName());

        return ResponseEntity.ok(documents);

    }
}
