package com.securepay.merchant_service.service;

import com.securepay.merchant_service.request.MerchantKycRequest;
import com.securepay.merchant_service.request.MerchantKycSubmissionRequest;
import com.securepay.merchant_service.response.MerchantKycResponse;
import com.securepay.merchant_service.response.MerchantKycReviewResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MerchantKycService {
    MerchantKycResponse submitKyc(String merchantId, MerchantKycRequest request);
    MerchantKycReviewResponse getKycForReview(String merchantId);
    MerchantKycResponse submitKycWithDocuments(
            String merchantId,
            MerchantKycSubmissionRequest request,
            List<MultipartFile> files
    );
}
