package com.securepay.order_service.client;

public interface MerchantVerificationClient {

    void verifyActiveMerchant(String merchantId);
}
