package com.securepay.merchant_service.response;

import com.securepay.merchant_service.enums.BusinessType;
import com.securepay.merchant_service.enums.KycStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MerchantKycResponse {
    private String merchantId;
    private Integer version;
    private BusinessType businessType;
    private KycStatus kycStatus;
    private String message;
}
