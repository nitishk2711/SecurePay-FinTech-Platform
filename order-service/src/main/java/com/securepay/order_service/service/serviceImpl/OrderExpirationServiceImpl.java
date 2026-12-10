package com.securepay.order_service.service.serviceImpl;

import com.securepay.order_service.component.OrderStateMachine;
import com.securepay.order_service.entity.Order;
import com.securepay.order_service.entity.OrderStatusHistory;
import com.securepay.order_service.enums.OrderStatus;
import com.securepay.order_service.exception.OrderNotFoundException;
import com.securepay.order_service.repository.OrderRepository;
import com.securepay.order_service.repository.OrderStatusHistoryRepository;
import com.securepay.order_service.service.OrderExpirationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class OrderExpirationServiceImpl implements OrderExpirationService {

    private final OrderRepository repository;
    private final OrderStatusHistoryRepository historyRepository;
    private final OrderStateMachine stateMachine;

    @Override
    @Transactional
    public void expireOrder(String orderId) {

        Order order = repository.findByOrderId(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));

        if (order.getExpiresAt() == null || order.getExpiresAt().isAfter(Instant.now())) {
            return;
        }

        if (order.getStatus() != OrderStatus.CREATED && order.getStatus() != OrderStatus.PENDING) {
            return;
        }

        OrderStatus previous = order.getStatus();

        stateMachine.validate(previous, OrderStatus.EXPIRED);

        order.setStatus(OrderStatus.EXPIRED);
        repository.save(order);

        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrderId(order.getOrderId());
        history.setPreviousStatus(previous);
        history.setNewStatus(OrderStatus.EXPIRED);
        history.setChangedBy("ORDER_EXPIRATION_SCHEDULER");
        history.setReason("Order payment window expired");

        historyRepository.save(history);
    }
}
