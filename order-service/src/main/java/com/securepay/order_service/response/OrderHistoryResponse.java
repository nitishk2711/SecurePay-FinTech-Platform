package com.securepay.order_service.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class OrderHistoryResponse {

    private String orderId;
    private String previousStatus;
    private String newStatus;
    private String changedBy;
    private String reason;
    private Instant createdAt;
}
