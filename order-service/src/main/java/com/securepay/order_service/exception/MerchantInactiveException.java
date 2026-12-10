package com.securepay.order_service.exception;

public class MerchantInactiveException extends RuntimeException {

    public MerchantInactiveException(String merchantId) {
        super("Merchant is inactive and cannot create orders. Merchant ID: " + merchantId);
    }
}
