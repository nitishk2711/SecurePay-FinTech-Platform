
package com.securepay.order_service.exception;

public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(String customerId) {
        super("Customer not found with ID: " + customerId);
    }
}
