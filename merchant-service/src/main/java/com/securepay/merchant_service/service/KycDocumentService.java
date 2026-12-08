package com.securepay.merchant_service.service;

import com.securepay.merchant_service.request.KycDocumentRequest;
import com.securepay.merchant_service.response.KycDocumentResponse;
import org.springframework.web.multipart.MultipartFile;

public interface KycDocumentService {
    KycDocumentResponse uploadDocument(
            String merchantId,
            KycDocumentRequest request,
            MultipartFile file
    );
}
