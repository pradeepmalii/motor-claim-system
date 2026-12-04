
package com.mcs.motor_claim_system.document.dto.response;

import com.mcs.motor_claim_system.document.entity.DocumentType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ClaimDocumentResponse {

    private Long id;

    private DocumentType documentType;

    private String fileName;

    private Long fileSize;

    private String contentType;

    private LocalDateTime uploadedAt;
}
