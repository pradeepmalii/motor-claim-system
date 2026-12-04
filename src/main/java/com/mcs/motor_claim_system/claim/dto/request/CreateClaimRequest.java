package com.mcs.motor_claim_system.claim.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class CreateClaimRequest {

    @NotBlank(message = "Vehicle number is required")
    private String vehicleNumber;

    @NotBlank(message = "RC number is required")
    private String rcNumber;

    @NotBlank(message = "Claimant name is required")
    private String claimantName;

    @NotBlank(message = "Contact number is required")
    private String contactNumber;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    private String email;

    @NotBlank(message = "Driving licence number is required")
    private String dlNumber;

    @NotBlank(message = "Policy number is required")
    private String policyNumber;

    @NotNull(message = "Incident date is required")
    @PastOrPresent(message = "Incident date cannot be in the future")
    private LocalDate incidentDate;

    @NotBlank(message = "Incident details are required")
    @Size(max = 2000, message = "Incident details cannot exceed 2000 characters")
    private String incidentDetails;

    @NotBlank(message = "Incident location is required")
    private String incidentLocation;

    @NotNull(message = "Claim amount is required")
    @DecimalMin(value = "0.01", message = "Claim amount must be greater than zero")
    @Digits(integer = 10, fraction = 2,
            message = "Claim amount must have at most 10 integer digits and 2 decimal places")
    private BigDecimal claimAmount;
}
