package com.shop.product_service.event;

import java.math.BigDecimal;
import java.util.List;

public record OrderCreatedEvent(Long orderId, Long userId, BigDecimal totalAmount, List<Item> items) {
    public record Item(String productId, int quantity) {}
}