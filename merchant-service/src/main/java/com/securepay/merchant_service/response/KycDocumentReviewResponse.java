package com.securepay.merchant_service.response;

import com.securepay.merchant_service.enums.DocumentVerificationStatus;
import com.securepay.merchant_service.enums.KycDocumentType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
@Getter
@AllArgsConstructor
public class KycDocumentReviewResponse {

    private String documentId;
    private KycDocumentType documentType;
    private String originalFileName;
    private String contentType;
    private Long fileSize;
    private DocumentVerificationStatus verificationStatus;
    private Instant uploadedAt;
    private Instant verifiedAt;
    private String rejectionReason;
}
