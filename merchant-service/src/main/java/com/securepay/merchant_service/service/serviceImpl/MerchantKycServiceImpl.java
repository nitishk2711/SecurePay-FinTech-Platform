
package com.securepay.merchant_service.service.serviceImpl;

import com.securepay.merchant_service.entity.KycDocument;
import com.securepay.merchant_service.entity.Merchant;
import com.securepay.merchant_service.entity.MerchantKyc;
import com.securepay.merchant_service.enums.DocumentVerificationStatus;
import com.securepay.merchant_service.enums.KycDocumentType;
import com.securepay.merchant_service.enums.KycStatus;
import com.securepay.merchant_service.repository.KycDocumentRepository;
import com.securepay.merchant_service.repository.MerchantKycRepository;
import com.securepay.merchant_service.repository.MerchantRepository;
import com.securepay.merchant_service.request.MerchantKycRequest;
import com.securepay.merchant_service.request.MerchantKycSubmissionRequest;
import com.securepay.merchant_service.response.KycDocumentReviewResponse;
import com.securepay.merchant_service.response.MerchantKycResponse;
import com.securepay.merchant_service.response.MerchantKycReviewResponse;
import com.securepay.merchant_service.service.KycFileStorageService;
import com.securepay.merchant_service.service.MerchantKycService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MerchantKycServiceImpl implements MerchantKycService {

    private final MerchantRepository merchantRepository;
    private final MerchantKycRepository merchantKycRepository;
    private final KycDocumentRepository kycDocumentRepository;
    private final KycFileStorageService kycFileStorageService;

    @Override
    @Transactional
    public MerchantKycResponse submitKyc(
            String merchantId,
            MerchantKycRequest request) {

        Merchant merchant = merchantRepository.findByMerchantId(merchantId)
                .orElseThrow(() ->
                        new RuntimeException("Merchant not found: " + merchantId));

        var latestKyc = merchantKycRepository
                .findTopByMerchantOrderByVersionDesc(merchant);

        int version = 1;

        if (latestKyc.isPresent()) {

            MerchantKyc previousKyc = latestKyc.get();

            if (previousKyc.getKycStatus() != KycStatus.ADDITIONAL_DOCUMENTS_REQUIRED) {
                throw new IllegalStateException(
                        "A new KYC application cannot be submitted while the previous application is "
                                + previousKyc.getKycStatus()
                );
            }

            version = previousKyc.getVersion() + 1;
        }

        MerchantKyc merchantKyc = new MerchantKyc();

        merchantKyc.setMerchant(merchant);
        merchantKyc.setVersion(version);
        merchantKyc.setBusinessType(request.getBusinessType());
        merchantKyc.setPanNumber(request.getPanNumber());
        merchantKyc.setGstNumber(request.getGstNumber());
        merchantKyc.setRegisteredAddress(request.getRegisteredAddress());
        merchantKyc.setKycStatus(KycStatus.PENDING);

        merchantKycRepository.save(merchantKyc);

        merchant.setKycStatus(KycStatus.PENDING);
        merchantRepository.save(merchant);

        return new MerchantKycResponse(
                merchant.getMerchantId(),
                version,
                merchantKyc.getBusinessType(),
                merchantKyc.getKycStatus(),
                "KYC application submitted successfully"
        );
    }

    @Override
    @Transactional
    public MerchantKycResponse submitKycWithDocuments(
            String merchantId,
            MerchantKycSubmissionRequest request,
            List<MultipartFile> files) {

        if (request == null || request.getKycDetails() == null) {
            throw new IllegalArgumentException("KYC details are required");
        }

        List<KycDocumentType> documentTypes = request.getDocumentTypes();

        if (documentTypes == null || documentTypes.isEmpty()) {
            throw new IllegalArgumentException("At least one document type is required");
        }

        if (files == null || files.isEmpty()) {
            throw new IllegalArgumentException("At least one document file is required");
        }

        if (documentTypes.size() != files.size()) {
            throw new IllegalArgumentException(
                    "Number of document types must match number of uploaded files"
            );
        }

        Merchant merchant = merchantRepository.findByMerchantId(merchantId)
                .orElseThrow(() ->
                        new RuntimeException("Merchant not found: " + merchantId));

        var latestKyc = merchantKycRepository
                .findTopByMerchantOrderByVersionDesc(merchant);

        int version = 1;

        if (latestKyc.isPresent()) {

            MerchantKyc previousKyc = latestKyc.get();

            if (previousKyc.getKycStatus() != KycStatus.ADDITIONAL_DOCUMENTS_REQUIRED) {
                throw new IllegalStateException(
                        "A new KYC application cannot be submitted while the previous application is "
                                + previousKyc.getKycStatus()
                );
            }

            version = previousKyc.getVersion() + 1;
        }

        MerchantKycRequest kycRequest = request.getKycDetails();

        MerchantKyc merchantKyc = new MerchantKyc();

        merchantKyc.setMerchant(merchant);
        merchantKyc.setVersion(version);
        merchantKyc.setBusinessType(kycRequest.getBusinessType());
        merchantKyc.setPanNumber(kycRequest.getPanNumber());
        merchantKyc.setGstNumber(kycRequest.getGstNumber());
        merchantKyc.setRegisteredAddress(kycRequest.getRegisteredAddress());
        merchantKyc.setKycStatus(KycStatus.PENDING);

        merchantKycRepository.save(merchantKyc);

        List<String> storedFiles = new ArrayList<>();

        try {

            for (int i = 0; i < files.size(); i++) {

                MultipartFile file = files.get(i);

                if (file == null || file.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Document file cannot be empty"
                    );
                }

                String storageKey = kycFileStorageService.storeFile(file);
                storedFiles.add(storageKey);

                KycDocument document = new KycDocument();

                document.setMerchantKyc(merchantKyc);
                document.setDocumentType(documentTypes.get(i));
                document.setOriginalFileName(file.getOriginalFilename());
                document.setStorageKey(storageKey);
                document.setContentType(file.getContentType());
                document.setFileSize(file.getSize());
                document.setVerificationStatus(
                        DocumentVerificationStatus.PENDING
                );

                kycDocumentRepository.save(document);
            }

            merchant.setKycStatus(KycStatus.PENDING);
            merchantRepository.save(merchant);

            List<String> filesToCleanup = List.copyOf(storedFiles);

            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCompletion(int status) {
                            if (status != STATUS_COMMITTED) {
                                filesToCleanup.forEach(
                                        kycFileStorageService::deleteFile
                                );
                            }
                        }
                    }
            );

        } catch (RuntimeException exception) {

            storedFiles.forEach(kycFileStorageService::deleteFile);
            throw exception;
        }

        return new MerchantKycResponse(
                merchant.getMerchantId(),
                version,
                merchantKyc.getBusinessType(),
                merchantKyc.getKycStatus(),
                "KYC application and documents submitted successfully"
        );
    }

    @Override
    @Transactional
    public MerchantKycReviewResponse getKycForReview(String merchantId) {

        Merchant merchant = merchantRepository.findByMerchantId(merchantId)
                .orElseThrow(() ->
                        new RuntimeException("Merchant not found: " + merchantId));

        MerchantKyc merchantKyc = merchantKycRepository
                .findTopByMerchantOrderByVersionDesc(merchant)
                .orElseThrow(() ->
                        new RuntimeException("KYC application not found for merchant"));

        List<KycDocument> documents =
                kycDocumentRepository.findByMerchantKyc(merchantKyc);

        List<KycDocumentReviewResponse> documentResponses = documents.stream()
                .map(document -> new KycDocumentReviewResponse(
                        document.getId(),
                        document.getDocumentType(),
                        document.getOriginalFileName(),
                        document.getContentType(),
                        document.getFileSize(),
                        document.getVerificationStatus(),
                        document.getUploadedAt(),
                        document.getVerifiedAt(),
                        document.getRejectionReason()
                ))
                .toList();

        return new MerchantKycReviewResponse(
                merchant.getMerchantId(),
                merchantKyc.getId(),
                merchantKyc.getVersion(),
                merchantKyc.getBusinessType(),
                merchantKyc.getPanNumber(),
                merchantKyc.getGstNumber(),
                merchantKyc.getRegisteredAddress(),
                merchantKyc.getKycStatus(),
                merchantKyc.getSubmittedAt(),
                merchantKyc.getReviewedAt(),
                merchantKyc.getRejectionReason(),
                documentResponses
        );
    }
}
