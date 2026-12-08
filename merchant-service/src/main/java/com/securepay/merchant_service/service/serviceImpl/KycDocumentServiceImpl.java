package com.securepay.merchant_service.service.serviceImpl;

import com.securepay.merchant_service.entity.KycDocument;
import com.securepay.merchant_service.entity.Merchant;
import com.securepay.merchant_service.entity.MerchantKyc;
import com.securepay.merchant_service.enums.DocumentVerificationStatus;
import com.securepay.merchant_service.enums.KycStatus;
import com.securepay.merchant_service.repository.KycDocumentRepository;
import com.securepay.merchant_service.repository.MerchantKycRepository;
import com.securepay.merchant_service.repository.MerchantRepository;
import com.securepay.merchant_service.request.KycDocumentRequest;
import com.securepay.merchant_service.response.KycDocumentResponse;
import com.securepay.merchant_service.service.KycDocumentService;
import com.securepay.merchant_service.service.KycFileStorageService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class KycDocumentServiceImpl implements KycDocumentService {

    private final MerchantRepository merchantRepository;
    private final MerchantKycRepository merchantKycRepository;
    private final KycDocumentRepository kycDocumentRepository;
    private final KycFileStorageService kycFileStorageService;

    @Override
    @Transactional
    public KycDocumentResponse uploadDocument(
            String merchantId,
            KycDocumentRequest request,
            MultipartFile file) {

        Merchant merchant = merchantRepository.findByMerchantId(merchantId)
                .orElseThrow(() ->
                        new RuntimeException("Merchant not found: " + merchantId));

        MerchantKyc merchantKyc = merchantKycRepository
                .findTopByMerchantOrderByVersionDesc(merchant)
                .orElseThrow(() ->
                        new RuntimeException("KYC application not found for merchant"));

        if (merchantKyc.getKycStatus() != KycStatus.PENDING
                && merchantKyc.getKycStatus() != KycStatus.ADDITIONAL_DOCUMENTS_REQUIRED) {
            throw new IllegalStateException(
                    "Documents cannot be uploaded when KYC status is "
                            + merchantKyc.getKycStatus());
        }

        String storageKey = kycFileStorageService.storeFile(file);

        KycDocument document = new KycDocument();
        document.setMerchantKyc(merchantKyc);
        document.setDocumentType(request.getDocumentType());
        document.setOriginalFileName(file.getOriginalFilename());
        document.setStorageKey(storageKey);
        document.setContentType(file.getContentType());
        document.setFileSize(file.getSize());
        document.setVerificationStatus(DocumentVerificationStatus.PENDING);

        KycDocument savedDocument = kycDocumentRepository.save(document);

        return new KycDocumentResponse(
                savedDocument.getId(),
                merchant.getMerchantId(),
                savedDocument.getDocumentType(),
                savedDocument.getOriginalFileName(),
                savedDocument.getFileSize(),
                savedDocument.getVerificationStatus(),
                savedDocument.getUploadedAt(),
                "KYC document uploaded successfully"
        );
    }
}
