package com.securepay.order_service.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.Map;

@Getter
@AllArgsConstructor
public class ApiErrorResponse {

    private int status;
    private String message;
    private Instant timestamp;
    private String path;
    private Map<String, String> validationErrors;
}
