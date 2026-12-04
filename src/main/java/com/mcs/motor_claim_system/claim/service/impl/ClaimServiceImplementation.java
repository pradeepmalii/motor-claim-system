package com.mcs.motor_claim_system.claim.service.impl;

import com.mcs.motor_claim_system.claim.dto.request.CreateClaimRequest;
import com.mcs.motor_claim_system.claim.dto.response.ClaimResponse;
import com.mcs.motor_claim_system.claim.dto.response.ClaimStatusHistoryResponse;
import com.mcs.motor_claim_system.claim.entity.Claim;
import com.mcs.motor_claim_system.claim.entity.ClaimStatus;
import com.mcs.motor_claim_system.claim.entity.ClaimStatusHistory;
import com.mcs.motor_claim_system.claim.repository.ClaimRepository;
import com.mcs.motor_claim_system.claim.repository.ClaimStatusHistoryRepository;
import com.mcs.motor_claim_system.claim.service.ClaimService;
import com.mcs.motor_claim_system.document.entity.DocumentType;
import com.mcs.motor_claim_system.document.repository.ClaimDocumentRepository;
import com.mcs.motor_claim_system.user.entity.User;
import com.mcs.motor_claim_system.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClaimServiceImplementation implements ClaimService {

    private final ClaimRepository claimRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final ClaimDocumentRepository claimDocumentRepository;
    private final ClaimStatusHistoryRepository claimStatusHistoryRepository;


    @Override
    @Transactional
    public ClaimResponse createClaim(CreateClaimRequest request, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"
                ));

        Claim claim = new Claim();

        claim.setVehicleNumber(request.getVehicleNumber());
        claim.setRcNumber(request.getRcNumber());
        claim.setClaimantName(request.getClaimantName());
        claim.setContactNumber(request.getContactNumber());
        claim.setEmail(request.getEmail());
        claim.setDlNumber(request.getDlNumber());
        claim.setPolicyNumber(request.getPolicyNumber());
        claim.setIncidentDate(request.getIncidentDate());
        claim.setIncidentDetails(request.getIncidentDetails());
        claim.setIncidentLocation(request.getIncidentLocation());
        claim.setClaimAmount(request.getClaimAmount());

        String claimNumber = generateClaimNumber();

        claim.setClaimNumber(claimNumber);
        claim.setUser(user);
        claim.setStatus(ClaimStatus.DRAFT);

        Claim savedClaim = claimRepository.save(claim);

        ClaimStatusHistory history = new ClaimStatusHistory();

        history.setClaim(savedClaim);
        history.setChangedBy(user);
        history.setOldStatus(null);
        history.setNewStatus(ClaimStatus.DRAFT);

        claimStatusHistoryRepository.save(history);

        log.info("Claim created successfully. Claim number: {}",
                savedClaim.getClaimNumber());

        return modelMapper.map(savedClaim, ClaimResponse.class);

    }

    @Override
    public ClaimResponse getClaimById(Long claimId, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found"
                ));

        Claim claim = claimRepository.findByIdAndUser(claimId, user)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Claim not found"
                ));

        return modelMapper.map(claim, ClaimResponse.class);

    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaimResponse> getMyClaims(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found"
                ));

        List<Claim> claims = claimRepository.findByUser(user);

        return claims.stream()
                .map(claim -> modelMapper.map(claim, ClaimResponse.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClaimResponse trackClaimStatus(String claimNumber, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found"
                ));

        Claim claim = claimRepository
                .findByClaimNumberAndUser(claimNumber, user)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Claim not found"
                ));

        return modelMapper.map(claim, ClaimResponse.class);

    }

    @Override
    @Transactional
    public ClaimResponse cancelClaim(Long claimId, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found"
                ));

        Claim claim = claimRepository.findByIdAndUser(claimId, user)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Claim not found"
                ));

        if (claim.getStatus() != ClaimStatus.DRAFT &&
                claim.getStatus() != ClaimStatus.SUBMITTED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only draft or submitted claims can be cancelled"
            );
        }

        ClaimStatus oldStatus = claim.getStatus();

        claim.setStatus(ClaimStatus.CANCELLED);

        Claim updatedClaim = claimRepository.save(claim);

        ClaimStatusHistory history = new ClaimStatusHistory();

        history.setClaim(updatedClaim);
        history.setChangedBy(user);
        history.setOldStatus(oldStatus);
        history.setNewStatus(ClaimStatus.CANCELLED);
        history.setRemarks("Claim cancelled by customer");

        claimStatusHistoryRepository.save(history);



        log.info("Claim {} cancelled successfully", updatedClaim.getClaimNumber());

        return modelMapper.map(updatedClaim, ClaimResponse.class);

    }

    @Override
    public ClaimResponse submitClaim(Long claimId, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Claim claim = claimRepository.findByIdAndUser(claimId, user)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Claim not found"));

        if (claim.getStatus() != ClaimStatus.DRAFT) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only draft claims can be submitted");
        }

        long drivingLicenseCount =
                claimDocumentRepository.countByClaimAndDocumentType(
                        claim, DocumentType.DRIVING_LICENSE);

        long registrationCertificateCount =
                claimDocumentRepository.countByClaimAndDocumentType(
                        claim, DocumentType.REGISTRATION_CERTIFICATE);

        long vehicleImageCount =
                claimDocumentRepository.countByClaimAndDocumentType(
                        claim, DocumentType.VEHICLE_IMAGE);

        if (drivingLicenseCount < 1 ||
                registrationCertificateCount < 1 ||
                vehicleImageCount < 2) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please upload DL, RC and at least 2 vehicle images before submitting");
        }

        ClaimStatus oldStatus = claim.getStatus();

        claim.setStatus(ClaimStatus.SUBMITTED);

        Claim savedClaim = claimRepository.save(claim);

        ClaimStatusHistory history = new ClaimStatusHistory();

        history.setClaim(savedClaim);
        history.setChangedBy(user);
        history.setOldStatus(oldStatus);
        history.setNewStatus(ClaimStatus.SUBMITTED);
        history.setRemarks("claim submitted by customer");

        claimStatusHistoryRepository.save(history);

        log.info("Claim {} submitted successfully",
                savedClaim.getClaimNumber());

        return modelMapper.map(savedClaim, ClaimResponse.class);

    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaimStatusHistoryResponse> getClaimStatusHistory(Long claimId, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found "
                ));

        Claim claim = claimRepository.findByIdAndUser(claimId, user)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Claim not found"
                ));

        List<ClaimStatusHistory> histories =
                claimStatusHistoryRepository.findByClaimOrderByChangedAtAsc(claim);

        return histories.stream()
                .map(history -> {

                    ClaimStatusHistoryResponse response = new ClaimStatusHistoryResponse();


                    response.setId(history.getId());
                    response.setOldStatus(history.getOldStatus());
                    response.setNewStatus(history.getNewStatus());
                    response.setRemarks(history.getRemarks());
                    response.setChangedAt(history.getChangedAt());

                    if (history.getChangedBy() != null) {
                        response.setChangedBy(history.getChangedBy().getFullName());
                    }

                    return response;
                })
                .toList();



    }

    private String generateClaimNumber() {

            String date = LocalDate.now()
                    .format(DateTimeFormatter.BASIC_ISO_DATE);

            String uniqueId = UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();

            return "MCS-" + date + "-" + uniqueId;
        }
        
}
