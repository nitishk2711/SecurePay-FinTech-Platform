package com.securepay.order_service.exception;

public class MerchantNotFoundException extends RuntimeException {

    public MerchantNotFoundException(String merchantId) {
        super("Merchant not found with ID: " + merchantId);
    }
}
