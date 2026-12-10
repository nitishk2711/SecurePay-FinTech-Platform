package com.securepay.order_service.service.serviceImpl;

import com.securepay.order_service.client.CustomerVerificationClient;
import com.securepay.order_service.client.MerchantVerificationClient;
import com.securepay.order_service.component.OrderStateMachine;
import com.securepay.order_service.entity.Order;
import com.securepay.order_service.entity.OrderStatusHistory;
import com.securepay.order_service.enums.OrderStatus;
import com.securepay.order_service.exception.DuplicateOrderException;
import com.securepay.order_service.exception.InvalidOrderStateException;
import com.securepay.order_service.exception.OrderNotFoundException;
import com.securepay.order_service.repository.OrderRepository;
import com.securepay.order_service.repository.OrderStatusHistoryRepository;
import com.securepay.order_service.request.CreateOrderRequest;
import com.securepay.order_service.response.OrderHistoryResponse;
import com.securepay.order_service.response.OrderResponse;
import com.securepay.order_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository repository;
    private final OrderStateMachine stateMachine;
    private final OrderStatusHistoryRepository historyRepository;
    private final MerchantVerificationClient merchantVerificationClient;
    private final CustomerVerificationClient customerVerificationClient;

    @Value("${securepay.order.expiration-minutes:30}")
    private long expirationMinutes;

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request, String idempotencyKey) {

        validateIdempotencyKey(idempotencyKey);
        String merchantId = request.getMerchantId().trim();

        merchantVerificationClient.verifyActiveMerchant(merchantId);

        if (request.getCustomerId() != null && !request.getCustomerId().isBlank()) {
            customerVerificationClient.verifyCustomer(request.getCustomerId());
        }

        var existingOrder = repository.findByMerchantIdAndIdempotencyKey(merchantId, idempotencyKey);

        if (existingOrder.isPresent()) {

            Order existing = existingOrder.get();
            if (sameRequest(existing, request)) {
                log.info("Returning existing order for idempotency key: {}", idempotencyKey);
                return toResponse(existing);
            }
            throw new DuplicateOrderException("Idempotency key has already been used with a different request.");
        }

        // 4. Create a new order.
        Order order = new Order();

        order.setOrderId("ORD_" + UUID.randomUUID());
        order.setMerchantId(merchantId);
        order.setCustomerId(request.getCustomerId());
        order.setAmount(request.getAmount());
        order.setCurrency(request.getCurrency().toUpperCase(Locale.ROOT));
        order.setDescription(request.getDescription());
        order.setIdempotencyKey(idempotencyKey);
        order.setStatus(OrderStatus.CREATED);

        // 5. Set expiration time.
        order.setExpiresAt(Instant.now().plus(expirationMinutes, ChronoUnit.MINUTES));

        try {
            Order saved = repository.saveAndFlush(order);
            saveStatusHistory(saved.getOrderId(), null, OrderStatus.CREATED, "ORDER_SERVICE", "Order created");
            log.info("Order created successfully: {}", saved.getOrderId());
            return toResponse(saved);

        } catch (DataIntegrityViolationException ex) {

            log.warn("Possible duplicate order request for merchant {}", merchantId);
            throw new DuplicateOrderException("An order with this idempotency key already exists.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrder(String orderId) {
        Order order = repository.findByOrderId(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
        return toResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse transitionStatus(String orderId, String nextStatus, String changedBy, String reason) {

        Order order = repository.findByOrderId(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));

        if (nextStatus == null || nextStatus.isBlank()) {
            throw new InvalidOrderStateException("Order status cannot be empty.");
        }

        OrderStatus next;

        try {
            next = OrderStatus.valueOf(nextStatus.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new InvalidOrderStateException("Unsupported order status: " + nextStatus);
        }

        OrderStatus previous = order.getStatus();

        // The state machine decides whether the transition is allowed.
        stateMachine.validate(previous, next);
        order.setStatus(next);
        Order saved = repository.saveAndFlush(order);

        // Save history in the same transaction as the status update.
        saveStatusHistory(saved.getOrderId(), previous, next, changedBy, reason);
        log.info("Order {} status changed from {} to {}", orderId, previous, next);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderHistoryResponse> getOrderHistory(String orderId) {
        // Ensure the order exists before retrieving its history.
        repository.findByOrderId(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
        return historyRepository.findByOrderIdOrderByCreatedAtAsc(orderId).stream().map(history ->
                new OrderHistoryResponse(history.getOrderId(), history.getPreviousStatus() == null ? null : history.getPreviousStatus().name(), history.getNewStatus().name(), history.getChangedBy(), history.getReason(), history.getCreatedAt())).toList();
    }

    private void saveStatusHistory(String orderId, OrderStatus previousStatus, OrderStatus newStatus, String changedBy, String reason) {

        OrderStatusHistory history = new OrderStatusHistory();

        history.setOrderId(orderId);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(changedBy == null || changedBy.isBlank() ? "SYSTEM" : changedBy);
        history.setReason(reason);

        historyRepository.save(history);
    }

    private void validateIdempotencyKey(String idempotencyKey) {

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency-Key header is required.");
        }

        if (idempotencyKey.length() > 128) {
            throw new IllegalArgumentException("Idempotency-Key cannot exceed 128 characters.");
        }
    }

    private boolean sameRequest(Order existing, CreateOrderRequest request) {
        String requestCurrency = request.getCurrency().toUpperCase(Locale.ROOT);
        return Objects.equals(existing.getMerchantId(), request.getMerchantId().trim()) && Objects.equals(existing.getCustomerId(),
                request.getCustomerId()) && existing.getAmount().compareTo(request.getAmount()) == 0 && Objects.equals(existing.getCurrency(), requestCurrency) && Objects.equals(existing.getDescription(), request.getDescription());
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(order.getOrderId(), order.getAmount(), order.getCurrency(), order.getStatus().name());
    }
}
