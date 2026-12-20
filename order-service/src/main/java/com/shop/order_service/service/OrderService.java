package com.shop.order_service.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shop.order_service.client.ProductClient;
import com.shop.order_service.dto.CreateOrderRequest;
import com.shop.order_service.dto.OrderItemRequest;
import com.shop.order_service.dto.OrderItemResponse;
import com.shop.order_service.dto.OrderResponse;
import com.shop.order_service.dto.ProductDto;
import com.shop.order_service.entity.Order;
import com.shop.order_service.entity.OrderItem;
import com.shop.order_service.entity.OrderStatus;
import com.shop.order_service.event.EventPublisher;
import com.shop.order_service.event.OrderCreatedEvent;
import com.shop.order_service.event.Topics;
import com.shop.order_service.exception.InsufficientStockException;
import com.shop.order_service.exception.OrderNotFoundException;
import com.shop.order_service.repository.OrderRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final EventPublisher eventPublisher;

    // Deliberately NOT @Transactional: we make remote calls first, and only
    // the final save (repository.save) opens a short database transaction.
    public OrderResponse createOrder(Long userId, CreateOrderRequest request) {
        Order order = Order.builder()
                .userId(userId)
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : request.items()) {
            ProductDto product = productClient.getProduct(itemReq.productId());

            // Quick early check only. The real stock reservation happens via Kafka in Step 7.
            if (product.stock() < itemReq.quantity()) {
                throw new InsufficientStockException(product.name(), product.stock(), itemReq.quantity());
            }

            OrderItem item = OrderItem.builder()
                    .productId(product.id())
                    .productName(product.name())
                    .unitPrice(product.price())
                    .quantity(itemReq.quantity())
                    .build();
            order.addItem(item);

            total = total.add(product.price().multiply(BigDecimal.valueOf(itemReq.quantity())));
        }

        order.setTotalAmount(total);
        Order saved = orderRepository.save(order);

        OrderCreatedEvent event = new OrderCreatedEvent(
                saved.getId(), saved.getUserId(), saved.getTotalAmount(),
                saved.getItems().stream()
                        .map(i -> new OrderCreatedEvent.Item(i.getProductId(), i.getQuantity()))
                        .toList());
        eventPublisher.publish(Topics.ORDER_CREATED, String.valueOf(saved.getId()), event);

        return toResponse(saved);
    }

    @Transactional
    public void cancelIfPending(Long orderId, String reason) {
        orderRepository.findById(orderId).ifPresentOrElse(order -> {
            if (order.getStatus() == OrderStatus.PENDING) {   // idempotent: only PENDING can be cancelled
                order.setStatus(OrderStatus.CANCELLED);
                log.warn("Order {} cancelled: {}", orderId, reason);
            }
        }, () -> log.warn("Order {} not found while cancelling", orderId));
    }

    @Transactional
    public void confirmIfPending(Long orderId) {
        orderRepository.findById(orderId).ifPresentOrElse(order -> {
            if (order.getStatus() == OrderStatus.PENDING) {   // idempotent
                order.setStatus(OrderStatus.CONFIRMED);
                log.info("Order {} confirmed", orderId);
            }
        }, () -> log.warn("Order {} not found while confirming", orderId));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getMyOrder(Long userId, Long orderId) {
        // Filtering by userId means users can't read each other's orders (returns 404, not 403).
        return orderRepository.findByIdAndUserId(orderId, userId)
                .map(this::toResponse)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    private OrderResponse toResponse(Order o) {
        List<OrderItemResponse> items = o.getItems().stream()
                .map(i -> new OrderItemResponse(
                        i.getProductId(), i.getProductName(), i.getUnitPrice(), i.getQuantity(),
                        i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity()))))
                .toList();
        return new OrderResponse(o.getId(), o.getUserId(), o.getStatus().name(),
                o.getTotalAmount(), items, o.getCreatedAt(), o.getUpdatedAt());
    }
}