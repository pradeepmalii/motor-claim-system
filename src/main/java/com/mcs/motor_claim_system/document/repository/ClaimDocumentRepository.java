package com.mcs.motor_claim_system.document.repository;

import com.mcs.motor_claim_system.claim.entity.Claim;
import com.mcs.motor_claim_system.document.entity.ClaimDocument;
import com.mcs.motor_claim_system.document.entity.DocumentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClaimDocumentRepository extends JpaRepository<ClaimDocument, Long> {

    List<ClaimDocument> findByClaim(Claim claim);

    long countByClaimAndDocumentType(
            Claim claim,
            DocumentType documentType
    );


}
