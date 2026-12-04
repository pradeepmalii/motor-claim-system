
package com.mcs.motor_claim_system.document.service.impl;

import com.mcs.motor_claim_system.claim.entity.Claim;
import com.mcs.motor_claim_system.claim.repository.ClaimRepository;
import com.mcs.motor_claim_system.config.FileStorageConfig;
import com.mcs.motor_claim_system.document.dto.request.ClaimDocumentUploadRequest;
import com.mcs.motor_claim_system.document.dto.response.ClaimDocumentResponse;
import com.mcs.motor_claim_system.document.entity.ClaimDocument;
import com.mcs.motor_claim_system.document.entity.DocumentType;
import com.mcs.motor_claim_system.document.repository.ClaimDocumentRepository;
import com.mcs.motor_claim_system.document.service.DocumentService;
import com.mcs.motor_claim_system.user.entity.User;
import com.mcs.motor_claim_system.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentServiceImplementation implements DocumentService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private final ClaimRepository claimRepository;
    private final UserRepository userRepository;
    private final ClaimDocumentRepository claimDocumentRepository;
    private final FileStorageConfig fileStorageConfig;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public List<String> uploadClaimDocuments(
            Long claimId,
            ClaimDocumentUploadRequest request,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Claim claim = claimRepository.findByIdAndUser(claimId, user)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Claim not found"));

        List<UploadFile> files = new ArrayList<>();

        files.add(new UploadFile(
                request.getDrivingLicense(),
                DocumentType.DRIVING_LICENSE));

        files.add(new UploadFile(
                request.getRegistrationCertificate(),
                DocumentType.REGISTRATION_CERTIFICATE));

        if (request.getVehicleImages() == null ||
                request.getVehicleImages().size() < 2 ||
                request.getVehicleImages().size() > 5) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Upload between 2 and 5 vehicle images");
        }

        request.getVehicleImages().forEach(file ->
                files.add(new UploadFile(file, DocumentType.VEHICLE_IMAGE)));

        // Validate all files before saving any of them.
        for (UploadFile uploadFile : files) {
            validateFile(uploadFile.file());
        }

        List<String> uploadedFiles = new ArrayList<>();
        List<Path> savedPaths = new ArrayList<>();

        try {
            Path basePath = fileStorageConfig.getUploadPath();

            Path uploadDirectory = basePath
                    .resolve(claim.getClaimNumber())
                    .normalize();

            if (!uploadDirectory.startsWith(basePath)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid upload path");
            }

            Files.createDirectories(uploadDirectory);

            for (UploadFile uploadFile : files) {

                MultipartFile file = uploadFile.file();

                String originalName = Path.of(
                        file.getOriginalFilename() == null
                                ? "uploaded-file"
                                : file.getOriginalFilename()
                ).getFileName().toString();

                String storedName = UUID.randomUUID()
                        + "_" + originalName;

                Path destination = uploadDirectory
                        .resolve(storedName)
                        .normalize();

                if (!destination.startsWith(uploadDirectory)) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid file name");
                }

                file.transferTo(destination);
                savedPaths.add(destination);

                ClaimDocument document = new ClaimDocument();

                document.setClaim(claim);
                document.setDocumentType(uploadFile.type());
                document.setFileName(originalName);
                document.setFilePath(destination.toString());
                document.setFileSize(file.getSize());
                document.setContentType(file.getContentType());

                claimDocumentRepository.save(document);

                uploadedFiles.add(originalName);
            }

        } catch (IOException exception) {

            deleteFiles(savedPaths);

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to upload claim documents",
                    exception);

        } catch (RuntimeException exception) {

            deleteFiles(savedPaths);
            throw exception;
        }

        log.info("Uploaded {} documents for claim {}",
                uploadedFiles.size(),
                claim.getClaimNumber());

        return uploadedFiles;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaimDocumentResponse> getClaimDocuments(Long claimId, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        Claim claim = claimRepository.findByIdAndUser(claimId, user)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Claim not found"));

        List<ClaimDocument> documents =
                claimDocumentRepository.findByClaim(claim);

        return documents.stream()
                .map(document -> {

                    ClaimDocumentResponse response = new ClaimDocumentResponse();

                    response.setId(document.getId());
                    response.setDocumentType(document.getDocumentType());
                    response.setFileName(document.getFileName());
                    response.setFileSize(document.getFileSize());
                    response.setContentType(document.getContentType());
                    response.setUploadedAt(document.getUploadedAt());

                    return response;

                        })
                .toList();

    }

    private void validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Uploaded file cannot be empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "File size cannot exceed 5 MB");
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !(contentType.equals("application/pdf") ||
                        contentType.equals("image/jpeg") ||
                        contentType.equals("image/png"))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only PDF, JPEG and PNG files are allowed");
        }
    }

    private void deleteFiles(List<Path> paths) {

        for (Path path : paths) {
            try {
                Files.deleteIfExists(path);
            } catch (IOException exception) {
                log.error("Failed to delete uploaded file: {}",
                        path, exception);
            }
        }
    }

    private record UploadFile(
            MultipartFile file,
            DocumentType type) {
    }
}
