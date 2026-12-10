package com.securepay.merchant_service.service;

import org.springframework.web.multipart.MultipartFile;

public interface KycFileStorageService {
    String storeFile(MultipartFile file);
    void deleteFile(String storageKey);
}
