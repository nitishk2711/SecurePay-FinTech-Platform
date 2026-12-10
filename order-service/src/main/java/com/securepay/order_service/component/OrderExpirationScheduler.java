package com.securepay.order_service.component;

import com.securepay.order_service.entity.Order;
import com.securepay.order_service.enums.OrderStatus;
import com.securepay.order_service.repository.OrderRepository;
import com.securepay.order_service.service.OrderExpirationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderExpirationScheduler {

    private final OrderRepository repository;
    private final OrderExpirationService expirationService;

    @Scheduled(fixedDelayString = "${securepay.order.expiration-check-ms:60000}")
    public void expireOrders() {

        List<Order> expiredOrders = repository.findTop100ByStatusInAndExpiresAtLessThanEqualOrderByExpiresAtAsc(
                List.of(OrderStatus.CREATED, OrderStatus.PENDING), Instant.now());

        for (Order order : expiredOrders) {
            try {
                expirationService.expireOrder(order.getOrderId());
            } catch (Exception ex) {
                log.error("Failed to expire order {}", order.getOrderId(), ex);
            }
        }
    }
}
