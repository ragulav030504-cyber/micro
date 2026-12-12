package com.shop.order_service.service;

import com.shop.order_service.client.ProductClient;
import com.shop.order_service.dto.*;
import com.shop.order_service.entity.Order;
import com.shop.order_service.entity.OrderItem;
import com.shop.order_service.entity.OrderStatus;
import com.shop.order_service.exception.InsufficientStockException;
import com.shop.order_service.exception.OrderNotFoundException;
import com.shop.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;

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
        return toResponse(orderRepository.save(order));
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