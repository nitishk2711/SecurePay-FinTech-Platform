package com.securepay.merchant_service.service.serviceImpl;

import com.securepay.merchant_service.service.KycFileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service

public class KycFileStorageServiceImpl implements KycFileStorageService {
    @Value("${kyc.file.storage-location:./private-kyc-documents}")
    private String storageLocation;

    @Override
    public String storeFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a PDF file");
        }

        if (!"application/pdf".equalsIgnoreCase(file.getContentType())) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }

        try {
            Path storagePath = Paths.get(storageLocation)
                    .toAbsolutePath()
                    .normalize();

            Files.createDirectories(storagePath);

            String storageKey = UUID.randomUUID() + ".pdf";

            Path targetPath = storagePath.resolve(storageKey).normalize();

            if (!targetPath.startsWith(storagePath)) {
                throw new IllegalArgumentException("Invalid file path");
            }

            Files.copy(file.getInputStream(), targetPath);

            return storageKey;

        } catch (IOException exception) {
            throw new RuntimeException("Failed to store KYC document", exception);
        }
    }
    @Override
    public void deleteFile(String storageKey) {

        if (storageKey == null || storageKey.isBlank()) {
            return;
        }

        try {
            Path storagePath = Paths.get(storageLocation)
                    .toAbsolutePath()
                    .normalize();

            Path filePath = storagePath.resolve(storageKey).normalize();

            if (!filePath.startsWith(storagePath)) {
                throw new IllegalArgumentException("Invalid file path");
            }

            Files.deleteIfExists(filePath);

        } catch (IOException exception) {
            throw new RuntimeException("Failed to delete KYC document", exception);
        }
    }
}
