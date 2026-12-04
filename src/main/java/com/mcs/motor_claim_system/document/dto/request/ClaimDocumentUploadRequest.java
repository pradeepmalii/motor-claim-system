package com.mcs.motor_claim_system.document.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Getter
@Setter
public class ClaimDocumentUploadRequest {

    @NotNull(message = "Driving licence is required")
    private MultipartFile drivingLicense;

    @NotNull(message = "Registration certificate is required")
    private MultipartFile registrationCertificate;

    @Size(min = 2, max = 5,
            message = "Upload between 2 and 5 vehicle images")
    private List<MultipartFile> vehicleImages;


}
