package com.securepay.order_service.controller;

import com.securepay.order_service.dto.ApiResponseDto;
import com.securepay.order_service.request.CreateOrderRequest;
import com.securepay.order_service.request.UpdateOrderStatusRequest;
import com.securepay.order_service.response.OrderResponse;
import com.securepay.order_service.response.OrderHistoryResponse;
import com.securepay.order_service.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Validated
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponseDto<OrderResponse>> createOrder(@Valid @RequestBody CreateOrderRequest request, @RequestHeader("Idempotency-Key") @NotBlank String idempotencyKey) {
        OrderResponse response = orderService.createOrder(request, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponseDto<>(HttpStatus.CREATED.value(), "Order created successfully", response));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponseDto<OrderResponse>> getOrder(@PathVariable @NotBlank String orderId) {
        OrderResponse response = orderService.getOrder(orderId);
        return ResponseEntity.ok(new ApiResponseDto<>(HttpStatus.OK.value(), "Order retrieved successfully", response));
    }

    @PatchMapping("/{orderId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDto<OrderResponse>> updateStatus(@PathVariable String orderId, @Valid @RequestBody UpdateOrderStatusRequest request, Principal principal) {
        OrderResponse response = orderService.transitionStatus(orderId, request.getStatus(), principal.getName(), request.getReason());
        return ResponseEntity.ok(new ApiResponseDto<>(HttpStatus.OK.value(), "Order status updated successfully", response));
    }

    @GetMapping("/{orderId}/history")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDto<List<OrderHistoryResponse>>> getHistory(@PathVariable String orderId) {
        List<OrderHistoryResponse> response = orderService.getOrderHistory(orderId);
        return ResponseEntity.ok(new ApiResponseDto<>(HttpStatus.OK.value(), "Order history retrieved successfully", response));
    }
}
