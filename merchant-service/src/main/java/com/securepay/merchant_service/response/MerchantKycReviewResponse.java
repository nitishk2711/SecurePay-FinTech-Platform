package com.securepay.merchant_service.response;

import com.securepay.merchant_service.enums.BusinessType;
import com.securepay.merchant_service.enums.KycStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.List;
@Getter
@AllArgsConstructor
public class MerchantKycReviewResponse {

    private String merchantId;
    private String kycApplicationId;
    private Integer version;
    private BusinessType businessType;
    private String panNumber;
    private String gstNumber;
    private String registeredAddress;
    private KycStatus kycStatus;
    private Instant submittedAt;
    private Instant reviewedAt;
    private String rejectionReason;
    private List<KycDocumentReviewResponse> documents;
}
