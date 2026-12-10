
package com.securepay.order_service.service;

import com.securepay.order_service.request.CreateOrderRequest;
import com.securepay.order_service.response.OrderResponse;
import com.securepay.order_service.response.OrderHistoryResponse;

import java.util.List;

public interface OrderService {

    OrderResponse createOrder(
            CreateOrderRequest request,
            String idempotencyKey
    );

    OrderResponse getOrder(String orderId);

    OrderResponse transitionStatus(
            String orderId,
            String nextStatus,
            String changedBy,
            String reason
    );

    List<OrderHistoryResponse> getOrderHistory(String orderId);
}
